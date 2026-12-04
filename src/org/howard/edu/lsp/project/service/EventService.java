package org.howard.edu.lsp.project.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import org.howard.edu.lsp.project.exception.DuplicateEventException;
import org.howard.edu.lsp.project.exception.EventNotFoundException;
import org.howard.edu.lsp.project.exception.InvalidEventStateException;
import org.howard.edu.lsp.project.exception.InvalidInputException;
import org.howard.edu.lsp.project.model.Event;
import org.howard.edu.lsp.project.model.EventStatus;
import org.howard.edu.lsp.project.model.Registration;
import org.howard.edu.lsp.project.repository.Repository;


/**
 * Creates, retrieves, modifies, closes and cancels events
 * (functional requirements 1&ndash;5).
 *
 * <p>A {@link Clock} is injected so that time-dependent rules, such as
 * "events may only be modified before the event date", can be tested
 * deterministically.</p>
 */
public class EventService {

    /** Where events are stored. */
    private final Repository<Event> events;
    /** Where registrations are stored; read to count seats in use. */
    private final Repository<Registration> registrations;
    /** Source of the current time. */
    private final Clock clock;

    /**
     * Creates the service.
     *
     * @param events where events are stored
     * @param registrations where registrations are stored; read to count seats in use
     * @param clock source of the current time
     */
    public EventService(Repository<Event> events, Repository<Registration> registrations, Clock clock) {
        this.events = events;
        this.registrations = registrations;
        this.clock = clock;
    }

    /**
     * Creates a new OPEN event.
     *
     * @param id unique event identifier
     * @param name event name
     * @param description event description
     * @param location event location
     * @param dateTime start date and time; must be in the future
     * @param capacity maximum number of attendees; must be positive
     * @return the new event
     * @throws InvalidInputException if any value is missing or invalid, or the date is not in the future
     * @throws DuplicateEventException if the identifier is already used
     */
    public Event createEvent(String id, String name, String description, String location,
                             LocalDateTime dateTime, int capacity) {
        Event event = new Event(id, name, description, location, dateTime, capacity);
        requireFutureDate(event.getDateTime());
        if (!events.add(event)) {
            throw new DuplicateEventException("An event with ID " + event.getId() + " already exists.");
        }
        return event;
    }

    /**
     * Retrieves an event by identifier.
     *
     * @param id the event identifier
     * @return the event
     * @throws EventNotFoundException if no such event exists
     */
    public Event getEvent(String id) {
        return events.findById(id)
                .orElseThrow(() -> new EventNotFoundException("No event found with ID " + id + "."));
    }
}
