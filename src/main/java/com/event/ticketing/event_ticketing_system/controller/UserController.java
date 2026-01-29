package com.event.ticketing.event_ticketing_system.controller;


import com.event.ticketing.event_ticketing_system.dto.TicketDto;
import com.event.ticketing.event_ticketing_system.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me/tickets")
    public ResponseEntity<List<TicketDto>> getMyTickets() {
        List<TicketDto> tickets = userService.findTicketsForCurrentUser();
        return ResponseEntity.ok(tickets);
    }
}
