package org.howard.edu.lsp.project.exception;

/**
 * Base class for every exception raised by the Howard University Event
 * Registration System when an operation would break a business rule or
 * receives invalid input.
 *
 * <p>All system exceptions are unchecked so callers are not forced to wrap
 * every call, but each specific subclass documents exactly which rule was
 * violated, allowing callers (and tests) to react precisely.</p>
 */
public class RegistrationSystemException extends RuntimeException {

    /** Serialization version. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates a new exception with the given detail message.
     *
     * @param message a human-readable explanation of what went wrong
     */
    public RegistrationSystemException(String message) {
        super(message);
    }
}