package com.event.ticketing.event_ticketing_system.dto;

import lombok.Data;

@Data
public class CheckoutRequest {

    private Long eventId;
    private Integer ticketQuantity;
}