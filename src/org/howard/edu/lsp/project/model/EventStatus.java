package org.howard.edu.lsp.project.model;

/**
 * The lifecycle status of an {@link Event}.
 */
public enum EventStatus {
    /** The event is accepting new registrations. */
    OPEN,
    /** Registration has been closed; the event will still take place. */
    CLOSED,
    /** The event has been canceled and will not take place. */
    CANCELED
}
