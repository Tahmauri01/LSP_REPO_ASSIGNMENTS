package org.howard.edu.lsp.project;

import java.time.Clock;

import org.howard.edu.lsp.project.model.Attendee;
import org.howard.edu.lsp.project.model.Event;
import org.howard.edu.lsp.project.model.Registration;
import org.howard.edu.lsp.project.repository.InMemoryRepository;
import org.howard.edu.lsp.project.repository.Repository;
import org.howard.edu.lsp.project.service.AttendeeService;
import org.howard.edu.lsp.project.service.EventService;
import org.howard.edu.lsp.project.service.RegistrationService;

/**
 * Entry point to the Howard University Event Registration System.
 *
 * <p>Wires the repositories and services together so that callers (JUnit
 * tests, the web server) need only one object. Each concern has its own
 * service:</p>
 * <ul>
 *   <li>{@link EventService} &ndash; events</li>
 *   <li>{@link AttendeeService} &ndash; attendees</li>
 *   <li>{@link RegistrationService} &ndash; registrations and queries</li>
 * </ul>
 */

public class EventRegistrationSystem {
    /** Service that manages events. */
    private final EventService events;
    /** Service that manages attendees. */
    private final AttendeeService attendees;
    /** Service that manages registrations and queries. */
    private final RegistrationService registrations;

    /**
     * Creates a system that stores data in memory and uses the system clock.
     */
    public EventRegistrationSystem() {
        this(Clock.systemDefaultZone());
    }

    /**
     * Creates a system that stores data in memory and uses the given clock.
     *
     * @param clock source of the current time; tests pass a fixed clock
     */
    public EventRegistrationSystem(Clock clock) {
        this(new InMemoryRepository<>(), new InMemoryRepository<>(), new InMemoryRepository<>(), clock);
    }

    /**
     * Creates a system on top of the given repositories, so a database-backed
     * repository can be substituted without changing any service code.
     *
     * @param eventRepository where events are stored
     * @param attendeeRepository where attendees are stored
     * @param registrationRepository where registrations are stored
     * @param clock source of the current time
     */
    public EventRegistrationSystem(Repository<Event> eventRepository,
                                   Repository<Attendee> attendeeRepository,
                                   Repository<Registration> registrationRepository,
                                   Clock clock) {
        this.events = new EventService(eventRepository, registrationRepository, clock);
        this.attendees = new AttendeeService(attendeeRepository);
        this.registrations = new RegistrationService(events, attendees, registrationRepository, clock);
    }

    /**
     * Returns the service that manages events.
     *
     * @return the event service
     */
    public EventService events() {
        return events;
    }

    /**
     * Returns the service that manages attendees.
     *
     * @return the attendee service
     */
    public AttendeeService attendees() {
        return attendees;
    }

    /**
     * Returns the service that manages registrations and related queries.
     *
     * @return the registration service
     */
    public RegistrationService registrations() {
        return registrations;
    }
}
