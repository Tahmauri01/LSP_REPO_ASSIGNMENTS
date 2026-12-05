package org.howard.edu.lsp.project.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.howard.edu.lsp.project.exception.DuplicateRegistrationException;
import org.howard.edu.lsp.project.exception.EventFullException;
import org.howard.edu.lsp.project.exception.EventNotOpenException;
import org.howard.edu.lsp.project.exception.RegistrationNotFoundException;
import org.howard.edu.lsp.project.model.Attendee;
import org.howard.edu.lsp.project.model.Event;
import org.howard.edu.lsp.project.model.Registration;
import org.howard.edu.lsp.project.repository.Repository;

/**
 * Registers attendees for events, cancels registrations and answers
 * event/attendee queries (functional requirements 8&ndash;11).
 *
 * <p>This class is where the registration business rules live: no duplicate
 * registrations, capacity never exceeded, no registrations for CLOSED or
 * CANCELED events, and canceling a registration frees its seat.</p>
 */
public class RegistrationService {
    
    /** Used to look up events and count seats. */
    private final EventService eventService;
    /** Used to look up attendees. */
    private final AttendeeService attendeeService;
    /** Where registrations are stored. */
    private final Repository<Registration> registrations;
    /** Source of the current time. */
    private final Clock clock;
    /** Next number to try when generating a registration ID. */
    private final AtomicInteger nextNumber = new AtomicInteger(1);

    /**
     * Creates the service.
     *
     * @param eventService used to look up events and count seats
     * @param attendeeService used to look up attendees
     * @param registrations where registrations are stored
     * @param clock source of registration timestamps
     */
    public RegistrationService(EventService eventService, AttendeeService attendeeService,
                               Repository<Registration> registrations, Clock clock) {
        this.eventService = eventService;
        this.attendeeService = attendeeService;
        this.registrations = registrations;
        this.clock = clock;
    }

    /**
     * Registers an attendee for an event. Succeeds only when the attendee
     * exists, the event exists, the event is OPEN, the attendee is not already
     * registered, and a seat is available.
     *
     * <p>Synchronized so two simultaneous requests can never take the last seat.</p>
     *
     * @param attendeeId the attendee identifier
     * @param eventId the event identifier
     * @return the new ACTIVE registration
     * @throws org.howard.edu.lsp.project.exception.AttendeeNotFoundException if the attendee does not exist
     * @throws org.howard.edu.lsp.project.exception.EventNotFoundException if the event does not exist
     * @throws EventNotOpenException if the event is CLOSED or CANCELED
     * @throws DuplicateRegistrationException if the attendee is already registered
     * @throws EventFullException if the event is at capacity
     */
    public synchronized Registration register(String attendeeId, String eventId) {
        Attendee attendee = attendeeService.getAttendee(attendeeId);
        Event event = eventService.getEvent(eventId);
        if (!event.isOpen()) {
            throw new EventNotOpenException("Event " + event.getId() + " is " + event.getStatus()
                    + " and is not accepting registrations.");
        }
        if (findActive(attendee.getId(), event.getId()) != null) {
            throw new DuplicateRegistrationException(attendee.getFullName()
                    + " is already registered for " + event.getName() + ".");
        }
        if (eventService.countActiveRegistrations(event.getId()) >= event.getCapacity()) {
            throw new EventFullException(event.getName() + " is full (capacity " + event.getCapacity() + ").");
        }
        Registration registration = new Registration(nextId(), attendee, event, LocalDateTime.now(clock));
        registrations.add(registration);
        return registration;
    }

    /**
     * Cancels a registration, making its seat available again.
     *
     * @param registrationId the registration identifier
     * @return the canceled registration
     * @throws RegistrationNotFoundException if no such registration exists
     * @throws org.howard.edu.lsp.project.exception.InvalidRegistrationStateException if it is already canceled
     */
    public synchronized Registration cancelRegistration(String registrationId) {
        Registration registration = getRegistration(registrationId);
        registration.cancel();
        return registration;
    }

    /**
     * Retrieves a registration by identifier.
     *
     * @param registrationId the registration identifier
     * @return the registration
     * @throws RegistrationNotFoundException if no such registration exists
     */
    public Registration getRegistration(String registrationId) {
        return registrations.findById(registrationId).orElseThrow(
                () -> new RegistrationNotFoundException("No registration found with ID " + registrationId + "."));
    }

    /**
     * Lists the attendees with an ACTIVE registration for an event.
     *
     * @param eventId the event identifier
     * @return the registered attendees in registration order
     * @throws org.howard.edu.lsp.project.exception.EventNotFoundException if the event does not exist
     */
    public List<Attendee> getAttendeesForEvent(String eventId) {
        Event event = eventService.getEvent(eventId);
        return registrations.findWhere(r -> r.isActive() && r.getEvent().equals(event))
                .stream().map(Registration::getAttendee).toList();
    }

    /**
     * Lists the events for which an attendee holds an ACTIVE registration.
     *
     * @param attendeeId the attendee identifier
     * @return the events in registration order
     * @throws org.howard.edu.lsp.project.exception.AttendeeNotFoundException if the attendee does not exist
     */
    public List<Event> getEventsForAttendee(String attendeeId) {
        return getActiveRegistrationsForAttendee(attendeeId).stream().map(Registration::getEvent).toList();
    }

    /**
     * Lists an attendee's ACTIVE registrations, which carry the registration
     * ID needed to cancel one.
     *
     * @param attendeeId the attendee identifier
     * @return the active registrations in registration order
     * @throws org.howard.edu.lsp.project.exception.AttendeeNotFoundException if the attendee does not exist
     */
    public List<Registration> getActiveRegistrationsForAttendee(String attendeeId) {
        Attendee attendee = attendeeService.getAttendee(attendeeId);
        return registrations.findWhere(r -> r.isActive() && r.getAttendee().equals(attendee));
    }

    /**
     * Finds the attendee's ACTIVE registration for an event, if any.
     *
     * @param attendeeId the attendee identifier
     * @param eventId the event identifier
     * @return the registration, or {@code null} if none exists
     */
    private Registration findActive(String attendeeId, String eventId) {
        return registrations.findWhere(r -> r.isActive()
                        && r.getAttendee().getId().equals(attendeeId)
                        && r.getEvent().getId().equals(eventId))
                .stream().findFirst().orElse(null);
    }

    /**
     * Generates the next unused registration identifier, such as {@code R-0001}.
     *
     * @return a new registration identifier
     */
    private String nextId() {
        String id;
        do {
            id = String.format("R-%04d", nextNumber.getAndIncrement());
        } while (registrations.exists(id));
        return id;
    }
}
