package com.event.ticketing.event_ticketing_system.service;




import com.event.ticketing.event_ticketing_system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Service to load user-specific data for Spring Security.
 * This class implements the UserDetailsService interface.
 */
@Service
@RequiredArgsConstructor // Lombok annotation for constructor injection
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Loads a user by their username (in our case, email).
     * This method is called by Spring Security's authentication manager.
     *
     * @param email The email of the user to load.
     * @return A UserDetails object representing the user.
     * @throws UsernameNotFoundException if the user with the given email is not found.
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Use the UserRepository to find the user by their email address.
        // If the user isn't found, the orElseThrow() will execute,
        // throwing the standard exception that Spring Security expects.
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
    }
}