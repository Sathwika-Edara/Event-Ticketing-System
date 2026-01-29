package com.event.ticketing.event_ticketing_system.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlatformAnalyticsDto {

    private BigDecimal totalRevenue;
    private Long totalTicketsSold;
    private Long totalUsers;
    private Long totalEvents;

}