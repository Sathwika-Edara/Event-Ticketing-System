package com.event.ticketing.event_ticketing_system.service;



import com.event.ticketing.event_ticketing_system.dto.CreateEventRequest;
import com.event.ticketing.event_ticketing_system.dto.EventDetailDto;
import com.event.ticketing.event_ticketing_system.dto.OrganizerDto;
import com.event.ticketing.event_ticketing_system.dto.UpdateEventRequest;
import com.event.ticketing.event_ticketing_system.model.Event;
import com.event.ticketing.event_ticketing_system.model.User;
import com.event.ticketing.event_ticketing_system.repository.EventRepository;
import com.event.ticketing.event_ticketing_system.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service class for handling business logic related to Events.
 * This class will be responsible for creating, retrieving, updating,
 * and deleting events, and will encapsulate all the business rules
 * associated with these operations.
 */
@Service // Marks this class as a Spring service component.
@RequiredArgsConstructor // Lombok annotation to create a constructor with all final fields.
public class EventService {

    /**
     * Injected EventRepository to interact with the event data in the database.
     * The 'final' keyword ensures that it is initialized in the constructor.
     */
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

   public Event createEvent(CreateEventRequest request){
       UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
       String username = userDetails.getUsername();

       User organizer =userRepository.findByEmail(username)
               .orElseThrow(() -> new IllegalStateException("Current user not found in the database"));
       Event event=Event.builder()
               .title(request.getTitle())
               .description(request.getDescription())
               .date(request.getDate())
               .location(request.getLocation())
               .ticketPrice(request.getTicketPrice())
               .totalTicketsAvailable(request.getTotalTicketsAvailable())
               // 4. CRUCIAL: Set the organizer of the event.
               .organizer(organizer)
               .build();
       return eventRepository.save(event);
   }

   public EventDetailDto getEventById(Long eventId){
       Event event= eventRepository.findById(eventId)
               .orElseThrow(()->new EntityNotFoundException("Event not found with ID: " + eventId));
       return mapToEventDetailDto(event);
   }

    public Event getEventEntityById(Long eventId) {
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
    }


    public Event updateEvent(Long eventId, UpdateEventRequest request) {

        Event existingEvent = getEventEntityById(eventId);

        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();


        String eventOwnerUsername = existingEvent.getOrganizer().getEmail();
   if (!currentUsername.equals(eventOwnerUsername)) {

            throw new AccessDeniedException("You are not the owner of this event.");
        }

        existingEvent.setTitle(request.getTitle());
        existingEvent.setDescription(request.getDescription());
        existingEvent.setDate(request.getDate());
        existingEvent.setLocation(request.getLocation());
        existingEvent.setTicketPrice(request.getTicketPrice());
        existingEvent.setTotalTicketsAvailable(request.getTotalTicketsAvailable());


        return eventRepository.save(existingEvent);
    }

    public List<Event> getEventsByOrganizer() {

        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();


        User organizer = userRepository.findByEmail(currentUsername)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found in database"));


        return eventRepository.findByOrganizer(organizer);
    }


    public void deleteEvent(Long eventId) {
        Event event = getEventEntityById (eventId);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();


        boolean isAdmin = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        boolean isOwner = event.getOrganizer().getEmail().equals(currentUsername);

        if (!isAdmin && !isOwner) {

            throw new AccessDeniedException("You are not authorized to delete this event.");
        }


        eventRepository.delete(event);
    }

    public Page<EventDetailDto> getAllEvents(
            Pageable pageable,
            String title,
            String location,
            LocalDate date
    ) {

        Specification<Event> spec =
                (root, query, cb) -> cb.conjunction();

        if (title != null && !title.isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(
                            cb.lower(root.get("title")),
                            "%" + title.toLowerCase() + "%"
                    )
            );
        }

        if (location != null && !location.isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(
                            cb.lower(root.get("location")),
                            "%" + location.toLowerCase() + "%"
                    )
            );
        }

        if (date != null) {
            LocalDateTime start = date.atStartOfDay();


            spec = spec.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("date"), start)
            );
        }

        Page<Event> eventsPage= eventRepository.findAll(spec, pageable);
        return  eventsPage.map(this:: mapToEventDetailDto);
    }


    private EventDetailDto mapToEventDetailDto(Event event) {
        OrganizerDto organizerDto = OrganizerDto.builder()
                .id(event.getOrganizer().getId())
                .name(event.getOrganizer().getName())
                .build();

        return EventDetailDto.builder()
                .id(event.getId())
                .title(event.getTitle())
                .description(event.getDescription())
                .date(event.getDate())
                .location(event.getLocation())
                .ticketPrice(event.getTicketPrice())
                .totalTicketsAvailable(event.getTotalTicketsAvailable())
                .organizer(organizerDto)
                .build();
    }

}

