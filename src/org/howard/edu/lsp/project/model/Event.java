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
}
