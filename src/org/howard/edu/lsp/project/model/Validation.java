package org.howard.edu.lsp.project.model;

import java.util.regex.Pattern;

import org.howard.edu.lsp.project.exception.InvalidInputException;

/**
 * Small collection of reusable input checks shared by the domain classes.
 *
 * <p>Centralizing validation keeps the rules consistent and keeps each
 * domain class focused on its own behavior.</p>
 */
public final class Validation {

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

    /**
     * Ensures an integer is strictly positive.
     *
     * @param value the value to check
     * @param fieldName the field name used in the error message
     * @return the same value
     * @throws InvalidInputException if the value is zero or negative
     */
    public static int requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new InvalidInputException(fieldName + " must be greater than zero.");
        }
        return value;
    }

    /**
     * Ensures an email address is present and well formed, returning it
     * trimmed and lower-cased.
     *
     * @param email the email address to check
     * @return the normalized email address
     * @throws InvalidInputException if the address is missing or malformed
     */
    public static String requireEmail(String email) {
        String trimmed = requireText(email, "Email");
        if (!EMAIL.matcher(trimmed).matches()) {
            throw new InvalidInputException("Email '" + trimmed + "' is not a valid email address.");
        }
        return trimmed.toLowerCase();
    }
}