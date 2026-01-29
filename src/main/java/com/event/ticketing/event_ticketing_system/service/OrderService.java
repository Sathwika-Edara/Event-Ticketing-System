package com.event.ticketing.event_ticketing_system.service;


import com.event.ticketing.event_ticketing_system.dto.CheckoutRequest;
import com.event.ticketing.event_ticketing_system.exception.InsufficientTicketsException;
import com.event.ticketing.event_ticketing_system.model.Event;
import com.event.ticketing.event_ticketing_system.model.Order;
import com.event.ticketing.event_ticketing_system.model.Ticket;
import com.event.ticketing.event_ticketing_system.model.User;
import com.event.ticketing.event_ticketing_system.repository.EventRepository;
import com.event.ticketing.event_ticketing_system.repository.OrderRepository;
import com.event.ticketing.event_ticketing_system.repository.TicketRepository;
import com.event.ticketing.event_ticketing_system.repository.UserRepository;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.model.StripeObject;
import com.stripe.net.Webhook;
import com.stripe.param.PaymentIntentCreateParams;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Service class to handle business logic related to orders and payments.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    @Value("${stripe.webhook.secret}")
    private String webhookSecret;

    private final OrderRepository orderRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final EmailService emailService;
    private final PdfGenerationService pdfGenerationService;
    private final OrderFulfillmentService fulfillmentService;

    @Transactional
    public String createPaymentIntent(CheckoutRequest request) throws StripeException {
        // We now need the current user to add their ID to the metadata
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new IllegalStateException("Current user not found in the database"));

        Event event = eventRepository.findAndLockById(request.getEventId())
                .orElseThrow(() -> new EntityNotFoundException("Event not found with ID: " + request.getEventId()));


        int ticketsAvailable = event.getTotalTicketsAvailable() - event.getTicketsSold();
        if (ticketsAvailable < request.getTicketQuantity()) {
            throw new InsufficientTicketsException(
                    "Not enough tickets available for event: " + event.getTitle() +
                            ". Requested: " + request.getTicketQuantity() + ", Available: " + ticketsAvailable
            );
        }

        // ... (calculation logic is unchanged)
        BigDecimal totalAmount = event.getTicketPrice().multiply(new BigDecimal(request.getTicketQuantity()));
        long amountInCents = totalAmount.multiply(new BigDecimal(100)).longValue();

        PaymentIntentCreateParams params =
                PaymentIntentCreateParams.builder()
                        .setAmount(amountInCents)
                        .setCurrency("usd")

                        // 🔑 Backend-controlled confirmation
                        .setConfirmationMethod(
                                PaymentIntentCreateParams.ConfirmationMethod.MANUAL
                        )
                        .setConfirm(false)
                        .addAllPaymentMethodType(List.of("card"))

                        // 🔐 Business metadata for fulfillment
                        .putMetadata("userId", user.getId().toString())
                        .putMetadata("eventId", event.getId().toString())
                        .putMetadata("ticketQuantity", request.getTicketQuantity().toString())
                        .build();

        PaymentIntent paymentIntent = PaymentIntent.create(params);
        return paymentIntent.getClientSecret();

    }


    public void handleStripeEvent(String payload, String sigHeader) {

        com.stripe.model.Event stripeEvent;

        try {
            stripeEvent = Webhook.constructEvent(payload, sigHeader, webhookSecret);
        } catch (SignatureVerificationException e) {
            log.error("❌ Invalid Stripe signature", e);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid signature");
        } catch (Exception e) {
            log.error("❌ Invalid Stripe payload", e);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid payload");
        }

        log.info("✅ Stripe event received. Type={}, ID={}",
                stripeEvent.getType(), stripeEvent.getId());

        Optional<StripeObject> stripeObject =
                stripeEvent.getDataObjectDeserializer().getObject();

        if (stripeObject.isEmpty()) {
            log.error("❌ Stripe event object empty. Event ID={}", stripeEvent.getId());
            return;
        }

        switch (stripeEvent.getType()) {

            case "payment_intent.succeeded": {
                PaymentIntent paymentIntent = (PaymentIntent) stripeObject.get();
                log.info("💰 payment_intent.succeeded: {}", paymentIntent.getId());
                fulfillmentService.fulfillOrder(paymentIntent);
                break;
            }

            case "payment_intent.payment_failed": {
                PaymentIntent failedIntent = (PaymentIntent) stripeObject.get();
                log.warn("❌ Payment failed for PaymentIntent {}",
                        failedIntent.getId());
                break;
            }

            default:
                log.info("ℹ️ Ignoring Stripe event type: {}",
                        stripeEvent.getType());
        }
    }




}