package com.event.ticketing.event_ticketing_system.repository;

import com.event.ticketing.event_ticketing_system.model.Ticket;
import com.event.ticketing.event_ticketing_system.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface TicketRepository extends JpaRepository<Ticket,Long> {

    List<Ticket> findByOrder_User(User user);
    List<Ticket> findByEvent_Id(Long eventId);
}
