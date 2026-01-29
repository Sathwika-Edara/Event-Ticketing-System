package com.event.ticketing.event_ticketing_system.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventDetailDto {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime date;
    private String location;
    private BigDecimal ticketPrice;
    private Integer totalTicketsAvailable;
    private OrganizerDto organizer;
}
