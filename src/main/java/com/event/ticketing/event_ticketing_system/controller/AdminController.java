package com.event.ticketing.event_ticketing_system.controller;

import com.event.ticketing.event_ticketing_system.dto.AdminEventViewDto;
import com.event.ticketing.event_ticketing_system.dto.UserDto;
import com.event.ticketing.event_ticketing_system.model.Role;
import com.event.ticketing.event_ticketing_system.model.User;
import com.event.ticketing.event_ticketing_system.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        List<UserDto> users = adminService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/events")
    public ResponseEntity<List<AdminEventViewDto>> getAllEvents() {
        List<AdminEventViewDto> events = adminService.getAllEvents();
        return ResponseEntity.ok(events);
    }

    @PostMapping("/approve-organizer/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> approveOrganizer(
            @PathVariable Long userId
    ) {
        adminService.approveOrganizer(userId);
        return ResponseEntity.ok("Organizer role granted");
    }

    @DeleteMapping("/users/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // Return 204 No Content on success
    public ResponseEntity<Void> deleteUser(@PathVariable Long userId) throws BadRequestException {
        adminService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/events/{eventId}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // Return 204 No Content on success
    public ResponseEntity<Void> deleteEvent(@PathVariable Long eventId) {
        adminService.deleteEvent(eventId);
        return ResponseEntity.noContent().build();
    }
}