package org.howard.edu.lsp.project.exception;

/**
 * Thrown when a registration would exceed an event's maximum capacity.
 * Enforces the business rule "Event capacity shall never be exceeded."
 */
public class EventFullException extends RegistrationSystemException {

    /** Serialization version. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates a new exception with the given detail message.
     *
     * @param message a human-readable explanation of what went wrong
     */
    public EventFullException(String message) {
        super(message);
    }
}
