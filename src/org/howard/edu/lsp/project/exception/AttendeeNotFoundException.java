package org.howard.edu.lsp.project.exception;

/**
 * Thrown when an operation refers to an attendee identifier that does not exist.
 */
public class AttendeeNotFoundException extends RegistrationSystemException {

    /** Serialization version. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates a new exception with the given detail message.
     *
     * @param message a human-readable explanation of what went wrong
     */
    public AttendeeNotFoundException(String message) {
        super(message);
    }
}
