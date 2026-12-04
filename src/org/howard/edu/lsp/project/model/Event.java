package org.howard.edu.lsp.project.model;

import java.time.LocalDateTime;
import java.util.Objects;

import org.howard.edu.lsp.project.exception.InvalidEventStateException;

/**
 * A university-sponsored activity that attendees may register to attend.
 *
 * <p>An event owns its own descriptive data and its status transitions
 * (OPEN &rarr; CLOSED, OPEN/CLOSED &rarr; CANCELED). Rules that depend on
 * other objects, such as the number of current registrations or the current
 * time, are enforced by {@code EventService}.</p>
 */

public class Event implements Identifiable {
    
    /** Unique identifier. */
    private final String id;
    /** Event name. */
    private String name;
    /** Event description. */
    private String description;
    /** Where the event takes place. */
    private String location;
    /** Date and time the event starts. */
    private LocalDateTime dateTime;
    /** Maximum number of attendees. */
    private int capacity;
    /** Current status. */
    private EventStatus status;

    /**
     * Creates a new event in the {@link EventStatus#OPEN} state.
     *
     * @param id unique event identifier
     * @param name event name
     * @param description event description
     * @param location event location
     * @param dateTime date and time the event starts
     * @param capacity maximum number of attendees; must be positive
     * @throws org.howard.edu.lsp.project.exception.InvalidInputException if any value is missing or invalid
     */
    public Event(String id, String name, String description, String location,
                 LocalDateTime dateTime, int capacity) {
        this.id = Validation.requireText(id, "Event ID");
        updateDetails(name, description, location, dateTime, capacity);
        this.status = EventStatus.OPEN;
    }

    /**
     * Replaces the descriptive details of this event after validating them.
     * Status is not affected.
     *
     * @param newName event name
     * @param newDescription event description
     * @param newLocation event location
     * @param newDateTime date and time the event starts
     * @param newCapacity maximum number of attendees; must be positive
     * @throws org.howard.edu.lsp.project.exception.InvalidInputException if any value is missing or invalid
     */
    public final void updateDetails(String newName, String newDescription, String newLocation,
                                    LocalDateTime newDateTime, int newCapacity) {
        String validName = Validation.requireText(newName, "Event name");
        String validDescription = Validation.requireText(newDescription, "Event description");
        String validLocation = Validation.requireText(newLocation, "Event location");
        LocalDateTime validDateTime = Validation.requireNonNull(newDateTime, "Event date and time");
        int validCapacity = Validation.requirePositive(newCapacity, "Event capacity");
        // Assign only after every value is known to be valid, so a failed
        // update never leaves the event half-changed.
        this.name = validName;
        this.description = validDescription;
        this.location = validLocation;
        this.dateTime = validDateTime;
        this.capacity = validCapacity;
    }

    /**
     * Closes the event to new registrations.
     *
     * @throws InvalidEventStateException if the event is not currently OPEN
     */
    public void close() {
        if (status != EventStatus.OPEN) {
            throw new InvalidEventStateException(
                "Event " + id + " cannot be closed because it is " + status + "."
            );
        }
        status = EventStatus.CLOSED;
    }

    /**
     * Cancels the event.
     *
     * @throws InvalidEventStateException if the event is already CANCELED
     */
    public void cancel() {
        if (status == EventStatus.CANCELED) {
            throw new InvalidEventStateException(
                "Event " + id + " is already canceled."
            );
        }
        status = EventStatus.CANCELED;
    }

    /**
     * Indicates whether the event is accepting registrations.
     *
     * @return {@code true} if the status is OPEN
     */
    public boolean isOpen() {
        return status == EventStatus.OPEN;
    }

    /**
     * Indicates whether the event's start time is at or before the given time.
     *
     * @param now the time to compare against
     * @return {@code true} if the event has already started
     */
    public boolean hasStarted(LocalDateTime now) {
        return !dateTime.isAfter(now);
    }

    /** {@inheritDoc} */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns the event name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the event description.
     *
     * @return the description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the event location.
     *
     * @return the location
     */
    public String getLocation() {
        return location;
    }

    /**
     * Returns the date and time the event starts.
     *
     * @return the start date and time
     */
    public LocalDateTime getDateTime() {
        return dateTime;
    }

    /**
     * Returns the maximum number of attendees.
     *
     * @return the capacity
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Returns the current status.
     *
     * @return the status
     */
    public EventStatus getStatus() {
        return status;
    }

    /**
     * Two events are equal when they have the same identifier.
     *
     * @param other the object to compare with
     * @return {@code true} if both are events with the same ID
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Event)) {
            return false;
        }
        return id.equals(((Event) other).id);
    }

    /**
     * Returns a hash code based on the identifier.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Returns a short description useful for logging and debugging.
     *
     * @return a string such as {@code Event[EV-1, Homecoming, OPEN]}
     */
    @Override
    public String toString() {
        return "Event[" + id + ", " + name + ", " + status + "]";
    }

}
