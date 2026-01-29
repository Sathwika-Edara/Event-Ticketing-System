package com.event.ticketing.event_ticketing_system.controller;


import com.event.ticketing.event_ticketing_system.dto.AttendeeDto;
import com.event.ticketing.event_ticketing_system.dto.OrganizerDashboardDto;
import com.event.ticketing.event_ticketing_system.model.Event;
import com.event.ticketing.event_ticketing_system.model.User;
import com.event.ticketing.event_ticketing_system.service.EventService;
import com.event.ticketing.event_ticketing_system.service.OrganizerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for actions specific to the ORGANIZER role.
 * This controller provides endpoints for an organizer to manage their own resources,
 * such as viewing their created events.
 */
@RestController
@RequestMapping("/api/organizers") // All endpoints here are prefixed with /api/organizer
@RequiredArgsConstructor
public class OrganizerController {

    private final EventService eventService;
    private final OrganizerService organizerService;


    @PostMapping("/request")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<String> requestOrganizer(
            Authentication authentication
    ) {
        User user = (User) authentication.getPrincipal();

        organizerService.requestOrganizerRole(user.getId());

        return ResponseEntity.ok("Organizer request submitted");
    }

    @GetMapping("/events")
    @PreAuthorize("hasRole('ORGANIZER')")
    public ResponseEntity<List<Event>> getOrganizerEvents() {

        List<Event> events = eventService.getEventsByOrganizer();
        return ResponseEntity.ok(events);
    }

    @GetMapping("/me/dashboard/{eventId}")
    @PreAuthorize("hasRole('ORGANIZER')")
    public ResponseEntity<OrganizerDashboardDto> getEventDashboard(@PathVariable Long eventId) {
        OrganizerDashboardDto dashboardData = organizerService.getDashboardData(eventId);
        return ResponseEntity.ok(dashboardData);
    }

    @GetMapping("/me/events/{eventId}/attendees")
    @PreAuthorize("hasRole('ORGANIZER')")
    public ResponseEntity<List<AttendeeDto>> getEventAttendees(@PathVariable Long eventId) {
        List<AttendeeDto> attendees = organizerService.getEventAttendees(eventId);
        return ResponseEntity.ok(attendees);
    }


}