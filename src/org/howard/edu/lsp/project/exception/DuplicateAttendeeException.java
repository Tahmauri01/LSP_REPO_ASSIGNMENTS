package org.howard.edu.lsp.project.exception;

/**
 * Thrown when an attendee is created with an identifier that is already in use.
 * Enforces the business rule "No duplicate attendee identifiers."
 */
public class DuplicateAttendeeException extends RegistrationSystemException {

    /** Serialization version. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates a new exception with the given detail message.
     *
     * @param message a human-readable explanation of what went wrong
     */
    public DuplicateAttendeeException(String message) {
        super(message);
    }
}
