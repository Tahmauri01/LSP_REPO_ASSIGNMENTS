package org.howard.edu.lsp.project.model;

import java.time.LocalDateTime;
import java.util.Objects;

import org.howard.edu.lsp.project.exception.InvalidRegistrationStateException;

/**
 * An attendee's participation in a specific event. Each registration links
 * exactly one {@link Attendee} to exactly one {@link Event}.
 */
public class Registration implements Identifiable {
    
    /** Unique identifier. */
    private final String id;
    /** The attendee who registered. */
    private final Attendee attendee;
    /** The event registered for. */
    private final Event event;
    /** When the registration was made. */
    private final LocalDateTime timestamp;
    /** Current status. */
    private RegistrationStatus status;

    /**
     * Creates a new {@link RegistrationStatus#ACTIVE} registration.
     *
     * @param id unique registration identifier
     * @param attendee the attendee who is registering
     * @param event the event being registered for
     * @param timestamp when the registration was made
     * @throws org.howard.edu.lsp.project.exception.InvalidInputException if any value is missing
     */
    public Registration(String id, Attendee attendee, Event event, LocalDateTime timestamp) {
        this.id = Validation.requireText(id, "Registration ID");
        this.attendee = Validation.requireNonNull(attendee, "Attendee");
        this.event = Validation.requireNonNull(event, "Event");
        this.timestamp = Validation.requireNonNull(timestamp, "Registration timestamp");
        this.status = RegistrationStatus.ACTIVE;
    }

    /**
     * Cancels this registration, releasing the attendee's seat.
     *
     * @throws InvalidRegistrationStateException if it is already canceled
     */
    public void cancel() {
        if (status == RegistrationStatus.CANCELED) {
            throw new InvalidRegistrationStateException("Registration " + id + " is already canceled.");
        }
        status = RegistrationStatus.CANCELED;
    }

    /**
     * Indicates whether this registration currently holds a seat.
     *
     * @return {@code true} if the status is ACTIVE
     */
    public boolean isActive() {
        return status == RegistrationStatus.ACTIVE;
    }

    /** {@inheritDoc} */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns the registered attendee.
     *
     * @return the attendee
     */
    public Attendee getAttendee() {
        return attendee;
    }

    /**
     * Returns the event registered for.
     *
     * @return the event
     */
    public Event getEvent() {
        return event;
    }

    /**
     * Returns when the registration was made.
     *
     * @return the registration timestamp
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Returns the current status.
     *
     * @return the status
     */
    public RegistrationStatus getStatus() {
        return status;
    }

    /**
     * Two registrations are equal when they have the same identifier.
     *
     * @param other the object to compare with
     * @return {@code true} if both are registrations with the same ID
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Registration)) {
            return false;
        }
        return id.equals(((Registration) other).id);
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
     * @return a string such as {@code Registration[R-1, A-1 -> EV-1, ACTIVE]}
     */
    @Override
    public String toString() {
        return "Registration[" + id + ", " + attendee.getId() + " -> " + event.getId() + ", " + status + "]";
    }

}
