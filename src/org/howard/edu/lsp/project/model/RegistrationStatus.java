package org.howard.edu.lsp.project.model;

/**
 * The status of a {@link Registration}.
 */
public enum RegistrationStatus {
    /** The attendee holds a seat at the event. */
    ACTIVE,
    /** The registration was canceled and no longer holds a seat. */
    CANCELED
}