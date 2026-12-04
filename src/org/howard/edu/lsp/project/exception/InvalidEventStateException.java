package org.howard.edu.lsp.project.exception;

/**
 * Thrown when an event operation is not allowed in the event's current state,
 * for example modifying an event after its date has passed, closing a
 * canceled event, or lowering capacity below the number of active registrations.
 */
public class InvalidEventStateException extends RegistrationSystemException {

    /** Serialization version. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates a new exception with the given detail message.
     *
     * @param message a human-readable explanation of what went wrong
     */
    public InvalidEventStateException(String message) {
        super(message);
    }
}
