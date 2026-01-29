package com.event.ticketing.event_ticketing_system.service;

import com.event.ticketing.event_ticketing_system.dto.AdminEventViewDto;
import com.event.ticketing.event_ticketing_system.dto.PlatformAnalyticsDto;
import com.event.ticketing.event_ticketing_system.dto.UserDto;
import com.event.ticketing.event_ticketing_system.model.Event;
import com.event.ticketing.event_ticketing_system.model.Role;
import com.event.ticketing.event_ticketing_system.model.User;
import com.event.ticketing.event_ticketing_system.repository.EventRepository;
import com.event.ticketing.event_ticketing_system.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final UserRepository userRepository;
    private final EventRepository eventRepository;

    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        // 1. Use the JpaRepository's built-in findAll() method to fetch all User entities.
        List<User> users = userRepository.findAll();

        // 2. Map the list of User entities to a list of our safe UserDto objects.
        // We use the Java Stream API and a private helper method for a clean transformation.
        return users.stream()
                .map(this::mapToUserDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AdminEventViewDto> getAllEvents() {
        List<Event> events = eventRepository.findAll();
        return events.stream()
                .map(this::mapToAdminEventViewDto)
                .collect(Collectors.toList());
    }


    public void approveOrganizer(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.isOrganizerRequested()) {
            throw new RuntimeException("No organizer request found for this user");
        }

        user.getRoles().add(Role.ROLE_ORGANIZER);
        user.setOrganizerRequested(false);

        userRepository.save(user);
    }

    @Transactional
    public void deleteEvent(Long eventId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User organizer = (User) authentication.getPrincipal();
        Event event = eventRepository.findByIdAndActiveTrue(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        if (!event.getOrganizer().getId().equals(organizer.getId())) {
            throw new RuntimeException("Not allowed");
        }

        event.setActive(false);
        eventRepository.save(event);
    }

    @Transactional
    public void deleteUser(Long userId) throws BadRequestException {
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found with ID: " + userId));

        if (!user.isActive()) {
            throw new EntityNotFoundException("User already deleted");
        }


        String currentAdminEmail =
                SecurityContextHolder.getContext()
                        .getAuthentication()
                        .getName();

        if (user.getEmail().equals(currentAdminEmail)) {
            throw new BadRequestException("Admins cannot delete their own account.");
        }
        user.setActive(false);

    }

    @Transactional(readOnly = true)
    public PlatformAnalyticsDto getPlatformAnalytics() {
        BigDecimal totalRevenue = eventRepository.calculateTotalRevenue();
        Long totalTicketsSold = eventRepository.calculateTotalTicketsSold();
        Long totalUsers = userRepository.count();
        Long totalEvents = eventRepository.count();

        // 3. Build and return the DTO.
        return PlatformAnalyticsDto.builder()
                .totalRevenue(totalRevenue)
                .totalTicketsSold(totalTicketsSold)
                .totalUsers(totalUsers)
                .totalEvents(totalEvents)
                .build();
    }




    private UserDto mapToUserDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRoles())
                .build();
    }

    private AdminEventViewDto mapToAdminEventViewDto(Event event) {
        return AdminEventViewDto.builder()
                .id(event.getId())
                .title(event.getTitle())
                .date(event.getDate())
                .location(event.getLocation())
                .ticketPrice(event.getTicketPrice())
                .ticketsSold(event.getTicketsSold())
                .totalTicketsAvailable(event.getTotalTicketsAvailable())
                .organizerId(event.getOrganizer().getId())
                .organizerName(event.getOrganizer().getName())
                .build();
    }
}
