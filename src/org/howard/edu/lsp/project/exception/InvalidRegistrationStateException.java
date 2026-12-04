package org.howard.edu.lsp.project.exception;

/**
 * Thrown when a registration operation is not allowed in the registration's
 * current state, for example canceling a registration that is already canceled.
 */
public class InvalidRegistrationStateException extends RegistrationSystemException {

    /** Serialization version. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates a new exception with the given detail message.
     *
     * @param message a human-readable explanation of what went wrong
     */
    public InvalidRegistrationStateException(String message) {
        super(message);
    }
}
