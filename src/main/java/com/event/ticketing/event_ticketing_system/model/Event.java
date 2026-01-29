package com.event.ticketing.event_ticketing_system.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents an Event entity in the database.
 * This class is mapped to the "events" table.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "events")

public class Event {

    /**
     * The unique identifier for the event.
     * This is the primary key for the "events" table.
     */
    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "event_sequence"
    )
    @SequenceGenerator(
            name = "event_sequence",
            sequenceName = "event_seq", // The name of the database sequence for events
            allocationSize = 1
    )
    private Long id;

    /**
     * The title of the event.
     * This column cannot be null.
     */
    @Column(name = "title", nullable = false)
    private String title;

    /**
     * A detailed description of the event.
     * Mapped to a TEXT type in the database to allow for long descriptions.
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * The date and time when the event is scheduled to take place.
     * This column cannot be null.
     */
    @Column(name = "date", nullable = false)
    private LocalDateTime date;

    /**
     * The physical location or venue of the event.
     * This column cannot be null.
     */
    @Column(name = "location", nullable = false)
    private String location;

    /**
     * The price of a single ticket for the event.
     * Using BigDecimal for precise financial calculations. This column cannot be null.
     */
    @Column(name = "ticket_price", nullable = false)
    private BigDecimal ticketPrice;

    /**
     * The total number of tickets available for this event.
     * This column cannot be null.
     */
    @Column(name = "total_tickets_available", nullable = false)
    private Integer totalTicketsAvailable;


    @Builder.Default
    private Integer ticketsSold=0;

    @Column(nullable = false)
    private boolean active = true;

    // The relationship to the User (organizer) will be added in the next task.

    @ManyToOne(fetch = FetchType.LAZY) // Best practice for performance
    @JoinColumn(name = "organizer_id", nullable = false) // Defines the foreign key column
    private User organizer;


}