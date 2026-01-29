package com.event.ticketing.event_ticketing_system.repository;

import com.event.ticketing.event_ticketing_system.model.Event;
import com.event.ticketing.event_ticketing_system.model.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventRepository extends JpaRepository<Event,Long>, JpaSpecificationExecutor<Event> {

    List<Event> findByOrganizer(User organizer);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Event> findAndLockById(Long id);

    List<Event> findByActiveTrue();

    Optional<Event> findByIdAndActiveTrue(Long id);

    @Query("""
    SELECT COALESCE(SUM(e.ticketPrice * e.ticketsSold), 0)
    FROM Event e
    WHERE e.active = true
    """)
    BigDecimal calculateTotalRevenue();

    @Query("""
    SELECT COALESCE(SUM(e.ticketsSold), 0)
    FROM Event e
    WHERE e.active = true
    """)
    Long calculateTotalTicketsSold();


}
