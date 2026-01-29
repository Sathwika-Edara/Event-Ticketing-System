package com.event.ticketing.event_ticketing_system.model;



import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Represents a User entity in the database.
 * This class is mapped to the "users" table.
 */
@Data // A Lombok annotation that bundles @Getter, @Setter, @ToString, @EqualsAndHashCode, and @RequiredArgsConstructor.
@Builder // A Lombok annotation to implement the Builder pattern for object creation.
@NoArgsConstructor // Lombok annotation to generate a no-argument constructor, which is required by JPA.
@AllArgsConstructor // Lombok annotation to generate a constructor with all arguments, useful for the Builder.
@Entity // Specifies that this class is a JPA entity and will be mapped to a database table.
@Table(name = "users") // Explicitly specifies the name of the database table as "users". This is a good practice to avoid potential naming conflicts.
public class User implements UserDetails {

    /**
     * The unique identifier for the user.
     * This is the primary key for the "users" table.
     */
    @Id // Marks this field as the primary key of the entity.
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE, // Specifies the primary key generation strategy. SEQUENCE is a robust choice for PostgreSQL.
            generator = "user_sequence" // References the sequence generator defined below.
    )
    @SequenceGenerator(
            name = "user_sequence", // The name of this sequence generator.
            sequenceName = "user_seq", // The name of the database sequence that will be created.
            allocationSize = 1 // The amount to increment the sequence by when new values are needed.
    )
    private Long id;

    /**
     * The full name of the user.
     * This column cannot be null.
     */
    @Column(name = "name", nullable = false)
    private String name;

    /**
     * The email address of the user.
     * This is used for login and must be unique across all users.
     * This column cannot be null.
     */
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    /**
     * The user's hashed password.
     * We will never store plain text passwords. This field will hold the result of a hashing algorithm (like BCrypt).
     * This column cannot be null.
     */
    @Column(name = "password", nullable = false)
    private String password;

    // The 'roles' field will be added in the next task after we define the Role enum.

    @ElementCollection(targetClass = Role.class, fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    @Builder.Default // Ensures that the collection is initialized with a default value (empty set) when using the builder.
    private Set<Role> roles = new HashSet<>();


    @OneToMany(
            mappedBy = "organizer", // Crucial for a bidirectional relationship
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Builder.Default
    @JsonIgnore
    private Set<Event> events = new HashSet<>();


    @OneToMany(
            mappedBy = "user", // Crucial for a bidirectional relationship
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Builder.Default
    @JsonIgnore
    private Set<Order> orders = new HashSet<>();

    @Column(name = "organizer_requested", nullable = false)
    @Builder.Default
    private boolean organizerRequested = false;

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;



    /**
     * Returns the authorities granted to the user.
     * We map our Set of Role enums to a Collection of SimpleGrantedAuthority objects.
     * Spring Security uses these authorities for authorization checks (e.g., @PreAuthorize).
     *
     * @return A collection of granted authorities.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return this.roles.stream()
                .map(role -> new SimpleGrantedAuthority(role.name()))
                .collect(Collectors.toList());
    }

    /**
     * The UserDetails interface requires a getUsername() method.
     * In our application, the user's email serves as their unique username.
     *
     * @return The user's email address.
     */
    @Override
    public String getUsername() {
        // Our 'username' is the email address.
        return this.email;
    }


    @Override
    public boolean isEnabled() {
        return this.active;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // Or backed by a real 'accountExpirationDate' field
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // Or backed by a real 'isLocked' field
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // Or backed by a real 'passwordLastUpdated' field
    }



}