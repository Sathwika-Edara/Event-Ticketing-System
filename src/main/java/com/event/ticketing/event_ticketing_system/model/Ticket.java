package com.event.ticketing.event_ticketing_system.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.util.UUID;

/**
 * Represents a single Ticket entity in the database.
 * Each ticket is unique and connects an Event to an Order.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tickets")
public class Ticket {

    /**
     * The internal primary key for the ticket, using a standard sequence.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "ticket_sequence")
    @SequenceGenerator(name = "ticket_sequence", sequenceName = "ticket_seq", allocationSize = 1)
    private Long id;

    /**
     * A universally unique identifier (UUID) for the ticket.
     * This code is what will be shown to the user and used for QR codes.
     * It is generated automatically and has a unique constraint.
     */
    @Column(name = "unique_code", nullable = false, unique = true, updatable = false)
    private String ticketCode;

    /**
     * The event for which this ticket is valid.
     * This establishes a Many-to-One relationship: many tickets can be for one event.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    /**
     * The order in which this ticket was purchased.
     * This establishes a Many-to-One relationship: many tickets can be part of one order.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    /**
     * A lifecycle callback method to generate a UUID before the entity is persisted.
     * This ensures the uniqueCode is set automatically when a new ticket is created.
     */
    @PrePersist
    public void prePersist() {
        if (this.ticketCode == null) {
            this.ticketCode = UUID.randomUUID().toString();
        }
    }
}