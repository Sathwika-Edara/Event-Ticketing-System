package com.event.ticketing.event_ticketing_system.service;


import com.event.ticketing.event_ticketing_system.dto.AuthenticationRequest;
import com.event.ticketing.event_ticketing_system.dto.AuthenticationResponse;
import com.event.ticketing.event_ticketing_system.dto.RegisterRequest;
import com.event.ticketing.event_ticketing_system.model.Role;
import com.event.ticketing.event_ticketing_system.model.User;
import com.event.ticketing.event_ticketing_system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * Service class to handle authentication logic like user registration and login.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    /**
     * Registers a new user in the system.
     *
     * @param request The registration request containing user details.
     * @return An AuthenticationResponse containing the JWT token for the new user.
     */
    public AuthenticationResponse register(RegisterRequest request) {
        // 1. Create a new User object from the request details.
        var user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
               .roles(Set.of(Role.ROLE_USER))
               .build();

        // 4. Save the new user to the database.
        userRepository.save(user);

        // 5. Generate a JWT token for the newly registered user.
        var jwtToken = jwtService.generateToken(user);

        // 6. Return the token in the response.
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .build();
    }

    /**
     * Authenticates an existing user.
     *
     * @param request The authentication request containing email and password.
     * @return An AuthenticationResponse containing the JWT token.
     */
    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        // 1. The AuthenticationManager will use the UserDetailsService and PasswordEncoder
        //    to verify the credentials. If they are invalid, it throws an exception.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // 2. If authentication is successful, find the user in the database.
        var user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(); // Should not happen if authentication passed.

        // 3. Generate a JWT token for the authenticated user.
        var jwtToken = jwtService.generateToken(user);

        // 4. Return the token in the response.
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .build();
    }
}