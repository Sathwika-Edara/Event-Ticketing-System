package com.event.ticketing.event_ticketing_system.service;

import com.event.ticketing.event_ticketing_system.dto.AttendeeDto;
import com.event.ticketing.event_ticketing_system.dto.OrganizerDashboardDto;
import com.event.ticketing.event_ticketing_system.model.Event;
import com.event.ticketing.event_ticketing_system.model.Ticket;
import com.event.ticketing.event_ticketing_system.model.User;
import com.event.ticketing.event_ticketing_system.repository.EventRepository;
import com.event.ticketing.event_ticketing_system.repository.TicketRepository;
import com.event.ticketing.event_ticketing_system.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrganizerService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;



    public void requestOrganizerRole(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.isOrganizerRequested()) {
            throw new RuntimeException("Organizer request already submitted");
        }

        user.setOrganizerRequested(true);
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public OrganizerDashboardDto getDashboardData(Long eventId) {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User organizer = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Organizer not found with email: " + username));


        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EntityNotFoundException("Event not found with ID: " + eventId));


        if (!event.getOrganizer().getId().equals(organizer.getId())) {
            throw new AccessDeniedException("You are not authorized to view the dashboard for this event.");
        }


        BigDecimal totalRevenue = event.getTicketPrice()
                .multiply(new BigDecimal(event.getTicketsSold()));


        return OrganizerDashboardDto.builder()
                .eventId(event.getId())
                .eventTitle(event.getTitle())
                .totalRevenue(totalRevenue)
                .ticketsSold(event.getTicketsSold())
                .ticketsAvailable(event.getTotalTicketsAvailable() - event.getTicketsSold())
                .totalTickets(event.getTotalTicketsAvailable())
                .build();
    }

    @Transactional(readOnly = true)
    public List<AttendeeDto> getEventAttendees(Long eventId) {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User organizer = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Organizer not found with email: " + username));


        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EntityNotFoundException("Event not found with ID: " + eventId));


        if (!event.getOrganizer().getId().equals(organizer.getId())) {
            throw new AccessDeniedException("You are not authorized to view attendees for this event.");
        }

        // 4. Fetch all tickets for the event using our new repository method.
        List<Ticket> tickets = ticketRepository.findByEvent_Id(eventId);

        // 5. Map the list of Ticket entities to a list of AttendeeDto objects.
        return tickets.stream()
                .map(this::mapToAttendeeDto)
                .collect(Collectors.toList());
    }

    /**
     * A private helper method to convert a Ticket entity to an AttendeeDto.
     *
     * @param ticket The Ticket entity to convert.
     * @return The corresponding AttendeeDto.
     */
    private AttendeeDto mapToAttendeeDto(Ticket ticket) {
        return AttendeeDto.builder()
                .ticketCode(ticket.getTicketCode())
                .userName(ticket.getOrder().getUser().getName())
                .userEmail(ticket.getOrder().getUser().getEmail())
                .build();
    }
}