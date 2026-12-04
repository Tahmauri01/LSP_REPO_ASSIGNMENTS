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

    /**
     * Returns every event in the order created.
     *
     * @return an unmodifiable list of events
     */
    public List<Event> getAllEvents() {
        return events.findAll();
    }

    /**
     * Returns every event with the given status.
     *
     * @param status the status to filter by
     * @return an unmodifiable list of matching events
     */
    public List<Event> getEventsByStatus(EventStatus status) {
        return events.findWhere(event -> event.getStatus() == status);
    }

    /**
     * Modifies an event's details. Allowed only before the event date, only
     * for events that are not canceled, and only if the new capacity can
     * still hold everyone already registered.
     *
     * @param id the event identifier
     * @param name new name
     * @param description new description
     * @param location new location
     * @param dateTime new start date and time; must be in the future
     * @param capacity new capacity
     * @return the updated event
     * @throws EventNotFoundException if no such event exists
     * @throws InvalidEventStateException if the event has started, is canceled,
     *         or the new capacity is below the number of active registrations
     * @throws InvalidInputException if any new value is missing or invalid
     */
    public Event updateEvent(String id, String name, String description, String location,
                             LocalDateTime dateTime, int capacity) {
        Event event = getEvent(id);
        if (event.getStatus() == EventStatus.CANCELED) {
            throw new InvalidEventStateException("Event " + id + " is canceled and cannot be modified.");
        }
        if (event.hasStarted(now())) {
            throw new InvalidEventStateException(
                    "Event " + id + " can no longer be modified because its date has passed.");
        }
        if (dateTime != null) {
            requireFutureDate(dateTime);
        }
        int seatsInUse = countActiveRegistrations(event.getId());
        if (capacity > 0 && capacity < seatsInUse) {
            throw new InvalidEventStateException("Capacity cannot be lowered to " + capacity + " because "
                    + seatsInUse + " attendees are already registered.");
        }
        event.updateDetails(name, description, location, dateTime, capacity);
        return event;
    }

    /**
     * Closes an event so it accepts no further registrations.
     *
     * @param id the event identifier
     * @return the closed event
     * @throws EventNotFoundException if no such event exists
     * @throws InvalidEventStateException if the event is not OPEN
     */
    public Event closeEvent(String id) {
        Event event = getEvent(id);
        event.close();
        return event;
    }

    /**
     * Cancels an event. Existing registrations are kept for the record so
     * attendees can still see the event (marked CANCELED) in their list.
     *
     * @param id the event identifier
     * @return the canceled event
     * @throws EventNotFoundException if no such event exists
     * @throws InvalidEventStateException if the event is already canceled
     */
    public Event cancelEvent(String id) {
        Event event = getEvent(id);
        event.cancel();
        return event;
    }

    /**
     * Counts the ACTIVE registrations for an event.
     *
     * @param eventId the event identifier
     * @return the number of seats in use
     */
    public int countActiveRegistrations(String eventId) {
        return registrations.findWhere(r -> r.isActive() && r.getEvent().getId().equals(eventId)).size();
    }

    /**
     * Returns how many seats are still available at an event.
     *
     * @param eventId the event identifier
     * @return capacity minus active registrations
     * @throws EventNotFoundException if no such event exists
     */
    public int getAvailableSeats(String eventId) {
        Event event = getEvent(eventId);
        return event.getCapacity() - countActiveRegistrations(event.getId());
    }

    /**
     * Returns the current time according to the injected clock.
     *
     * @return the current date and time
     */
    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }

    /**
     * Ensures a date and time lies in the future.
     *
     * @param dateTime the date and time to check
     * @throws InvalidInputException if it is now or in the past
     */
    private void requireFutureDate(LocalDateTime dateTime) {
        if (!dateTime.isAfter(now())) {
            throw new InvalidInputException("Event date and time must be in the future.");
        }
    }
}
