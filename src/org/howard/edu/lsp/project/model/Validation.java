package org.howard.edu.lsp.project.model;

import java.util.regex.Pattern;
import org.howard.edu.lsp.project.exception.InvalidInputException;

/**
 * Small collection of reusable input checks shared by the domain classes.
 *
 * <p>Centralizing validation keeps the rules consistent and keeps each
 * domain class focused on its own behavior.</p>
 */
public class Validation {

    /** A deliberately simple email pattern: something@something.tld. */
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    /**
     * Prevents instantiation of this utility class.
     */
    private Validation() {
    }

    /**
     * Ensures a text value is present and returns it trimmed.
     *
     * @param value the value to check
     * @param fieldName the field name used in the error message
     * @return the trimmed value
     * @throws InvalidInputException if the value is {@code null} or blank
     */
    public static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException(fieldName + " is required.");
        }
        return value.trim();
    }

    /**
     * Ensures a value is not {@code null}.
     *
     * @param <T> the type of the value
     * @param value the value to check
     * @param fieldName the field name used in the error message
     * @return the same value
     * @throws InvalidInputException if the value is {@code null}
     */
    public static <T> T requireNonNull(T value, String fieldName) {
        if (value == null) {
            throw new InvalidInputException(fieldName + " is required.");
        }
        return value;
    }
}
