package org.howard.edu.lsp.project.model;

/**
 * A domain object that is uniquely identified by a string identifier.
 *
 * <p>Implemented by {@link Event}, {@link Attendee} and {@link Registration}
 * so that a single generic repository can store any of them.</p>
 */
public interface Identifiable {

    /**
     * Returns the unique identifier of this object.
     *
     * @return the identifier; never {@code null} or blank
     */
    String getId();
}