package org.howard.edu.lsp.project.model;

import java.util.Objects;

/**
 * An individual eligible to participate in university events.
 *
 * <p>Attendees are immutable: the specification only requires creating and
 * retrieving them.</p>
 */
public class Attendee implements Identifiable {
    
    /** Unique identifier. */
    private final String id;
    /** First name. */
    private final String firstName;
    /** Last name. */
    private final String lastName;
    /** Email address (lower-case). */
    private final String email;

    /**
     * Creates a new attendee.
     *
     * @param id unique attendee identifier (for example a Howard student ID)
     * @param firstName first name
     * @param lastName last name
     * @param email email address; stored lower-cased
     * @throws org.howard.edu.lsp.project.exception.InvalidInputException if any value is missing or invalid
     */
    public Attendee(String id, String firstName, String lastName, String email) {
        this.id = Validation.requireText(id, "Attendee ID");
        this.firstName = Validation.requireText(firstName, "First name");
        this.lastName = Validation.requireText(lastName, "Last name");
        this.email = Validation.requireEmail(email);
    }

    /** {@inheritDoc} */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns the first name.
     *
     * @return the first name
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Returns the last name.
     *
     * @return the last name
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Returns the first and last name separated by a space.
     *
     * @return the full name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Returns the email address.
     *
     * @return the email address
     */
    public String getEmail() {
        return email;
    }

}
