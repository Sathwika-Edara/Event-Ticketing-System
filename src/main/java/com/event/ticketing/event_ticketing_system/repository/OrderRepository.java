package com.event.ticketing.event_ticketing_system.repository;

import com.event.ticketing.event_ticketing_system.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface OrderRepository  extends JpaRepository<Order,Long> {
    boolean existsByPaymentIntentId(String paymentIntentId);
}
