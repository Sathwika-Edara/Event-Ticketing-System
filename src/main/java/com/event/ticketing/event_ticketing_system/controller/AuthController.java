package com.event.ticketing.event_ticketing_system.controller;


import com.event.ticketing.event_ticketing_system.dto.AuthenticationRequest;
import com.event.ticketing.event_ticketing_system.dto.AuthenticationResponse;
import com.event.ticketing.event_ticketing_system.dto.RegisterRequest;
import com.event.ticketing.event_ticketing_system.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller to handle authentication-related endpoints like /register and /login.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Endpoint for user registration.
     *
     * @param request The registration request payload.
     * @return A ResponseEntity containing the authentication token.
     */
    @PostMapping("/register")
    public ResponseEntity<AuthenticationResponse> register(
            @RequestBody RegisterRequest request
    ) {


        // The @RequestBody annotation tells Spring to deserialize the incoming JSON into our RegisterRequest DTO.
        return ResponseEntity.ok(authService.register(request));
    }

    /**
     * Endpoint for user authentication (login).
     *
     * @param request The authentication request payload.
     * @return A ResponseEntity containing the authentication token.
     */
    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> authenticate(
            @RequestBody AuthenticationRequest request
    ) {
        return ResponseEntity.ok(authService.authenticate(request));
    }
}
