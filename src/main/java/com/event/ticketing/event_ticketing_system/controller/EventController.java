package com.event.ticketing.event_ticketing_system.controller;


import com.event.ticketing.event_ticketing_system.dto.CreateEventRequest;
import com.event.ticketing.event_ticketing_system.dto.EventDetailDto;
import com.event.ticketing.event_ticketing_system.dto.UpdateEventRequest;
import com.event.ticketing.event_ticketing_system.model.Event;
import com.event.ticketing.event_ticketing_system.model.User;
import com.event.ticketing.event_ticketing_system.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

/**
 * REST controller for managing events.
 * This controller provides endpoints for creating, reading, updating, and deleting events.
 */
@RestController // Combination of @Controller and @ResponseBody. Tells Spring this controller's methods return JSON.
@RequestMapping("/api/events") // Maps all methods in this controller to the base URL /api/events.
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    /**
     * Endpoint to create a new event.
     * This endpoint is secured and only accessible to users with the 'ORGANIZER' role.
     *
     * @param request The request body containing the details for the new event.
     * @return A ResponseEntity with status 201 Created, including the Location header
     *         pointing to the newly created event and the event data in the body.
     */
    @PostMapping
    @PreAuthorize("hasRole('ORGANIZER')")
    public ResponseEntity<Event> createEvent(@RequestBody CreateEventRequest request) {


        Event createdEvent = eventService.createEvent(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest() // Starts with the current request's URL (/api/events)
                .path("/{id}") // Appends a path variable template
                .buildAndExpand(createdEvent.getId()) // Binds the new event's ID to the template
                .toUri(); // Converts it to a URI object.


        return ResponseEntity.created(location).body(createdEvent);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventDetailDto> getEventById(@PathVariable Long id) {
        // @PathVariable extracts the 'id' value from the URL path (/api/events/{id}).
        EventDetailDto eventDto = eventService.getEventById(id);
        return ResponseEntity.ok(eventDto);
    }


    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ORGANIZER')")
    public ResponseEntity<Event> updateEvent(@PathVariable Long id, @RequestBody UpdateEventRequest request) {
        Event updatedEvent = eventService.updateEvent(id, request);
        return ResponseEntity.ok(updatedEvent);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {

        eventService.deleteEvent(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<Page<EventDetailDto>> getAllEvents(Pageable pageable,@RequestParam(required = false) String title,
                                                    @RequestParam(required = false) String location,
                                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date){
        Page<EventDetailDto> eventsPage=eventService.getAllEvents(pageable,title,location,date);
        return ResponseEntity.ok(eventsPage);
    }
}