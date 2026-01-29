package com.event.ticketing.event_ticketing_system.service;

import com.event.ticketing.event_ticketing_system.exception.InsufficientTicketsException;
import com.event.ticketing.event_ticketing_system.model.Event;
import com.event.ticketing.event_ticketing_system.model.Order;
import com.event.ticketing.event_ticketing_system.model.Ticket;
import com.event.ticketing.event_ticketing_system.model.User;
import com.event.ticketing.event_ticketing_system.repository.EventRepository;
import com.event.ticketing.event_ticketing_system.repository.OrderRepository;
import com.event.ticketing.event_ticketing_system.repository.TicketRepository;
import com.event.ticketing.event_ticketing_system.repository.UserRepository;
import com.stripe.model.PaymentIntent;
import jakarta.persistence.EntityNotFoundException;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderFulfillmentService {
    private final EventRepository eventRepository;
    private final OrderRepository orderRepository;
    private final TicketRepository ticketRepository;
    private final EmailService emailService;
    private final PdfGenerationService pdfGenerationService;
    private final UserRepository userRepository;

    @Transactional
    public void fulfillOrder(PaymentIntent paymentIntent) {
        // 1. IDEMPOTENCY CHECK: See if we've already processed this payment.
        // This prevents creating duplicate orders if Stripe sends the same webhook multiple times.
        Map<String, String> metadata = paymentIntent.getMetadata();

        if (metadata == null ||
                !metadata.containsKey("userId") ||
                !metadata.containsKey("eventId") ||
                !metadata.containsKey("ticketQuantity")) {

            log.error("❌ Missing metadata for PaymentIntent {}. Metadata={}",
                    paymentIntent.getId(), metadata);
            return;
        }

        if (orderRepository.existsByPaymentIntentId(paymentIntent.getId())) {
            log.warn("Order with PaymentIntent ID {} has already been processed. Skipping.", paymentIntent.getId());
            return;
        }

        // 2. Extract metadata and find corresponding entities.
        String userIdStr = paymentIntent.getMetadata().get("userId");
        String eventIdStr = paymentIntent.getMetadata().get("eventId");
        int ticketQuantity = Integer.parseInt(paymentIntent.getMetadata().get("ticketQuantity"));

        User user = userRepository.findById(Long.parseLong(userIdStr))
                .orElseThrow(() -> new EntityNotFoundException("User not found for ID: " + userIdStr));
        Event event = eventRepository.findAndLockById(Long.parseLong(eventIdStr))
                .orElseThrow(() -> new EntityNotFoundException("Event not found for ID: " + eventIdStr));

        int ticketsAvailable = event.getTotalTicketsAvailable() - event.getTicketsSold();
        if (ticketsAvailable < ticketQuantity) {
            // This situation should be very rare, but if it happens, it means an oversell
            // was about to occur. We must stop and log a critical error.
            log.error("CRITICAL: Oversell attempt detected during fulfillment for Event ID {}. PaymentIntent: {}. Aborting fulfillment.",
                    event.getId(), paymentIntent.getId());
            // In a real production system, you would immediately trigger an automatic refund via the Stripe API here.
            throw new InsufficientTicketsException("Oversell detected during final fulfillment check. Transaction rolled back.");
        }

        // 5. UPDATE INVENTORY: This is the moment of truth. We increment the ticketsSold count.
        event.setTicketsSold(event.getTicketsSold() + ticketQuantity);

        // Explicitly saving the updated event makes the intent clear.
        // Within a transaction, JPA's dirty checking would likely handle this, but being explicit is safer.
        eventRepository.save(event);


        // 3. Create the Order record.
        Order order = new Order();
        order.setPaymentIntentId(paymentIntent.getId());
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setTotalAmount(new BigDecimal(paymentIntent.getAmount()).divide(new BigDecimal(100))); // Convert cents back to dollars
        order.setStatus("COMPLETED");

        // The magic of @Transactional: save the order first.
        Order savedOrder = orderRepository.save(order);

        // 4. Create the Ticket records.
        List<Ticket> tickets = new ArrayList<>();
        for (int i = 0; i < ticketQuantity; i++) {
            Ticket ticket = new Ticket();
            // Generate a unique code for each ticket.
            ticket.setTicketCode(UUID.randomUUID().toString());
            ticket.setEvent(event);
            ticket.setOrder(savedOrder); // Link to the newly saved order.
            tickets.add(ticket);
        }

        // 5. Save all tickets in a single batch operation.
        ticketRepository.saveAll(tickets);

        log.info("✅ Successfully fulfilled Order {} with {} tickets. Inventory for Event {} updated to {} sold.",
                savedOrder.getId(), tickets.size(), event.getId(), event.getTicketsSold());

        try{
            Ticket firstTicket=tickets.get(0);
            log.info("Generating PDF for ticket: {}", firstTicket.getTicketCode());
            byte[] pdfBytes = pdfGenerationService.generateTicketPDF(firstTicket);
            String subject = "Your Ticket for: " + event.getTitle();
            String body = String.format(
                    "<h1>Thank you for your purchase, %s!</h1>" +
                            "<p>Attached is your ticket for the event: <strong>%s</strong>.</p>" +
                            "<p>Please have the QR code ready for scanning at the event entrance.</p>" +
                            "<p>Order ID: %d</p>",
                    user.getName(), event.getTitle(), savedOrder.getId()
            );
            String attachmentName = "ticket-" + firstTicket.getTicketCode() + ".pdf";
            emailService.sendEmailWithAttachment(user.getEmail(), subject, body, pdfBytes, attachmentName);

            log.info("Email dispatch initiated for order ID: {}. The calling thread will now be released.", savedOrder.getId());

        } catch (Exception e) {
            log.error("CRITICAL: Failed to generate PDF or send ticket email for order ID: {}. " +
                            "The order is successfully saved in the database. Please investigate this failure manually.",
                    savedOrder.getId(), e);
        }


    }
}
