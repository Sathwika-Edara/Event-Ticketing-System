package com.event.ticketing.event_ticketing_system.dto;



import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for carrying data from the client to update an existing Event.
 * While identical to CreateEventRequest for now, having a separate DTO
 * allows for future flexibility (e.g., making some fields optional for updates).
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateEventRequest {
    private String title;
    private String description;
    private LocalDateTime date;
    private String location;
    private BigDecimal ticketPrice;
    private Integer totalTicketsAvailable;
}