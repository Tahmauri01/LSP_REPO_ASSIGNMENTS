package org.howard.edu.lsp.project.exception;

/**
 * Thrown when an attendee tries to register for an event whose status is
 * CLOSED or CANCELED. Enforces the business rule "Canceled or CLOSED events
 * shall not accept new registrations."
 */
public class EventNotOpenException extends RegistrationSystemException {

    /** Serialization version. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates a new exception with the given detail message.
     *
     * @param message a human-readable explanation of what went wrong
     */
    public EventNotOpenException(String message) {
        super(message);
    }
}