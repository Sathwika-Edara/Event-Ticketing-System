package com.event.ticketing.event_ticketing_system.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Represents an Order entity in the database, capturing a transaction.
 * This class is mapped to the "orders" table.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "orders") // Explicitly naming our table 'orders'
public class Order {

    /**
     * The unique identifier for the order.
     * Primary key for the "orders" table, using a sequence for generation.
     */
    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "order_sequence"
    )
    @SequenceGenerator(
            name = "order_sequence",
            sequenceName = "order_seq",
            allocationSize = 1
    )
    private Long id;

    @Column(name = "payment_intent_id", unique = true, nullable = false)
    private String paymentIntentId;


    /**
     * The timestamp when the order was created.
     * Using LocalDateTime to capture date and time without timezone information.
     */
    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate;

    /**
     * The total amount for the order.
     * Using BigDecimal is crucial for accurate financial calculations.
     */
    @Column(name = "total_amount", nullable = false)
    private BigDecimal totalAmount;

    @Column(name = "status", nullable = false)
    private String status;

    /**
     * The user who placed the order. This establishes a Many-to-One relationship.
     * Many orders can be placed by one user.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // The relationship to the tickets in this order will be added in a future task.
    // We will create a @OneToMany relationship here once the Ticket entity exists.
    @OneToMany(
            mappedBy = "order", // Crucial for a bidirectional relationship
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Builder.Default
     private Set<Ticket> tickets = new HashSet<>();
}