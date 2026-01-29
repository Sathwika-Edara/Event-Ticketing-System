package com.event.ticketing.event_ticketing_system.service;

import com.event.ticketing.event_ticketing_system.dto.EventSummaryDto;
import com.event.ticketing.event_ticketing_system.dto.TicketDto;
import com.event.ticketing.event_ticketing_system.model.Ticket;
import com.event.ticketing.event_ticketing_system.model.User;
import com.event.ticketing.event_ticketing_system.repository.TicketRepository;
import com.event.ticketing.event_ticketing_system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;

    @Transactional(readOnly = true)
    public List<TicketDto> findTicketsForCurrentUser(){
        String username= SecurityContextHolder.getContext().getAuthentication().getName();
        User user=userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));
        List<Ticket> tickets=ticketRepository.findByOrder_User(user);
        return tickets.stream()
                .map(this::mapToTicketDto)
                .collect(Collectors.toList());

    }

    private TicketDto mapToTicketDto(Ticket ticket){
        EventSummaryDto eventDto = EventSummaryDto.builder()
                .id(ticket.getEvent().getId())
                .title(ticket.getEvent().getTitle())
                .date(ticket.getEvent().getDate())
                .location(ticket.getEvent().getLocation())
                .build();


        return TicketDto.builder()
                .ticketCode(ticket.getTicketCode())
                .eventSummaryDto(eventDto)
                .build();
    }
}
