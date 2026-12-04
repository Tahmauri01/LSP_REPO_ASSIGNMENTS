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

}
