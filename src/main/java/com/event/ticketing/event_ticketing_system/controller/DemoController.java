package com.event.ticketing.event_ticketing_system.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo")
public class  DemoController {

    /**demo
     * An endpoint accessible to anyone, regardless of authentication status.
     * This is because we permitted "/api/demo/**" in SecurityConfig for testing.
     *
     * @return A welcome message.
     */
    @GetMapping("/public")
    public ResponseEntity<String> sayHelloPublic() {
        return ResponseEntity.ok("Hello from a PUBLIC endpoint!");
    }

    /**
     * An endpoint accessible ONLY to authenticated users, regardless of their role.
     * @PreAuthorize checks if the user's identity is present in the Security Context.
     *
     * @return A welcome message for authenticated users.
     */
    @GetMapping("/user-only")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<String> sayHelloAuthenticated() {
        return ResponseEntity.ok("Hello from a SECURED endpoint! You are an authenticated user.");
    }

    /**
     * An endpoint accessible ONLY to users with the 'ROLE_ORGANIZER' authority.
     *
     * @return A welcome message for organizers.
     */
    @GetMapping("/organizer-only")
    @PreAuthorize("hasRole('ORGANIZER')")
    public ResponseEntity<String> sayHelloOrganizer() {
        return ResponseEntity.ok("Hello from an ORGANIZER-only endpoint!");
    }

    /**
     * An endpoint accessible ONLY to users with the 'ROLE_ADMIN' authority.
     *
     * @return A welcome message for admins.
     */
    @GetMapping("/admin-only")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> sayHelloAdmin() {
        return ResponseEntity.ok("Hello from an ADMIN-only endpoint!");
    }
}
