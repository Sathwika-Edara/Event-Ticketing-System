package com.event.ticketing.event_ticketing_system.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketDto {
   private String ticketCode;
    private EventSummaryDto eventSummaryDto;
}
