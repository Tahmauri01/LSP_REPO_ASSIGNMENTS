package org.howard.edu.lsp.project.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.howard.edu.lsp.project.exception.InvalidInputException;
import org.howard.edu.lsp.project.exception.InvalidRegistrationStateException;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link Registration}.
 */
class RegistrationTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 9, 1, 9, 0);
    private final Attendee attendee = new Attendee("A1", "Zora", "Hurston", "z@howard.edu");
    private final Event event = new Event("EV-1", "Lecture", "Talk", "Founders Library", NOW.plusDays(7), 10);

    @Test
    void newRegistrationIsActiveAndLinksOneAttendeeToOneEvent() {
        Registration r = new Registration("R-1", attendee, event, NOW);
        assertEquals("R-1", r.getId());
        assertSame(attendee, r.getAttendee());
        assertSame(event, r.getEvent());
        assertEquals(NOW, r.getTimestamp());
        assertEquals(RegistrationStatus.ACTIVE, r.getStatus());
        assertTrue(r.isActive());
    }

    @Test
    void cancelChangesStatusAndCannotBeRepeated() {
        Registration r = new Registration("R-1", attendee, event, NOW);
        r.cancel();
        assertEquals(RegistrationStatus.CANCELED, r.getStatus());
        assertFalse(r.isActive());
        assertThrows(InvalidRegistrationStateException.class, r::cancel);
    }

    @Test
    void missingValuesAreRejected() {
        assertThrows(InvalidInputException.class, () -> new Registration("", attendee, event, NOW));
        assertThrows(InvalidInputException.class, () -> new Registration("R", null, event, NOW));
        assertThrows(InvalidInputException.class, () -> new Registration("R", attendee, null, NOW));
        assertThrows(InvalidInputException.class, () -> new Registration("R", attendee, event, null));
    }

    @Test
    void equalityById() {
        Registration r1 = new Registration("R-1", attendee, event, NOW);
        Registration same = new Registration("R-1", attendee, event, NOW.plusHours(1));
        Registration other = new Registration("R-2", attendee, event, NOW);
        assertEquals(r1, same);
        assertEquals(r1.hashCode(), same.hashCode());
        assertNotEquals(r1, other);
        assertNotEquals(r1, "R-1");
        assertEquals(r1, r1);
        assertTrue(r1.toString().contains("A1 -> EV-1"));
    }
}