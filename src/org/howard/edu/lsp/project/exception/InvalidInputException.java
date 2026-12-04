package org.howard.edu.lsp.project.exception;

/**
 * Thrown when a value supplied to the system is missing or malformed, for example
 * a blank event name, an invalid email address or a non-positive capacity.
 */
public class InvalidInputException extends RegistrationSystemException {

    /** Serialization version. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates a new exception with the given detail message.
     *
     * @param message a human-readable explanation of what went wrong
     */
    public InvalidInputException(String message) {
        super(message);
    }  
}
