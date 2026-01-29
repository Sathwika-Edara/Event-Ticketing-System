package com.event.ticketing.event_ticketing_system.dto;



import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for carrying data from the client to create a new Event.
 * This decouples our API layer from our internal data model (the Event entity).
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateEventRequest {
    private String title;
    private String description;
    private LocalDateTime date;
    private String location;
    private BigDecimal ticketPrice;
    private Integer totalTicketsAvailable;
}