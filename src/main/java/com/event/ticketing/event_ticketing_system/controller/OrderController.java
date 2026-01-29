package com.event.ticketing.event_ticketing_system.controller;


import com.event.ticketing.event_ticketing_system.dto.CheckoutRequest;
import com.event.ticketing.event_ticketing_system.dto.CheckoutResponse;
import com.event.ticketing.event_ticketing_system.service.OrderService;
import com.stripe.exception.StripeException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController
{
    private  final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }


    @PostMapping("/checkout")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<CheckoutResponse> checkout(@RequestBody CheckoutRequest request) throws StripeException {
        String clientSecret = orderService.createPaymentIntent(request);
        return ResponseEntity.ok(new CheckoutResponse(clientSecret));
    }
}
