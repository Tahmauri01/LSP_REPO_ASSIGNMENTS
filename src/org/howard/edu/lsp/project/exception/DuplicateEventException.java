package org.howard.edu.lsp.project.exception;

/**
 * Thrown when an event is created with an identifier that is already in use.
 * Enforces the business rule "No duplicate event identifiers."
 */
public class DuplicateEventException extends RegistrationSystemException {

    /** Serialization version. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates a new exception with the given detail message.
     *
     * @param message a human-readable explanation of what went wrong
     */
    public DuplicateEventException(String message) {
        super(message);
    }
}
