package org.howard.edu.lsp.project.exception;

/**
 * Thrown when an attendee who already holds an ACTIVE registration for an event
 * tries to register for it again. Enforces the business rule "No attendee may
 * register more than once for the same event."
 */
public class DuplicateRegistrationException extends RegistrationSystemException {

    /** Serialization version. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates a new exception with the given detail message.
     *
     * @param message a human-readable explanation of what went wrong
     */
    public DuplicateRegistrationException(String message) {
        super(message);
    }
}
