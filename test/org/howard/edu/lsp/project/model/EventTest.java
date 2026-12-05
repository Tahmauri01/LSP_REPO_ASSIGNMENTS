package org.howard.edu.lsp.project.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.howard.edu.lsp.project.exception.InvalidEventStateException;
import org.howard.edu.lsp.project.exception.InvalidInputException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link Event}.
 */
class EventTest {

    private static final LocalDateTime WHEN = LocalDateTime.of(2026, 10, 24, 18, 0);
    private Event event;

    /** Creates a fresh event before each test. */
    @BeforeEach
    void setUp() {
        event = new Event("EV-1", "Homecoming Concert", "Annual concert", "Burr Gymnasium", WHEN, 100);
    }

    @Test
    @DisplayName("A new event stores its details and starts OPEN")
    void constructorStoresValues() {
        assertEquals("EV-1", event.getId());
        assertEquals("Homecoming Concert", event.getName());
        assertEquals("Annual concert", event.getDescription());
        assertEquals("Burr Gymnasium", event.getLocation());
        assertEquals(WHEN, event.getDateTime());
        assertEquals(100, event.getCapacity());
        assertEquals(EventStatus.OPEN, event.getStatus());
        assertTrue(event.isOpen());
    }

    @Test
    @DisplayName("Text fields are trimmed")
    void constructorTrimsText() {
        Event e = new Event("  EV-2 ", "  Name ", " Desc ", " Loc ", WHEN, 1);
        assertEquals("EV-2", e.getId());
        assertEquals("Name", e.getName());
        assertEquals("Desc", e.getDescription());
        assertEquals("Loc", e.getLocation());
    }

    @Test
    @DisplayName("Missing or blank values are rejected")
    void constructorRejectsMissingValues() {
        assertThrows(InvalidInputException.class, () -> new Event(null, "n", "d", "l", WHEN, 1));
        assertThrows(InvalidInputException.class, () -> new Event(" ", "n", "d", "l", WHEN, 1));
        assertThrows(InvalidInputException.class, () -> new Event("id", "", "d", "l", WHEN, 1));
        assertThrows(InvalidInputException.class, () -> new Event("id", "n", null, "l", WHEN, 1));
        assertThrows(InvalidInputException.class, () -> new Event("id", "n", "d", "  ", WHEN, 1));
        assertThrows(InvalidInputException.class, () -> new Event("id", "n", "d", "l", null, 1));
    }

    @Test
    @DisplayName("Capacity must be at least 1 (boundary)")
    void capacityBoundary() {
        assertThrows(InvalidInputException.class, () -> new Event("id", "n", "d", "l", WHEN, 0));
        assertThrows(InvalidInputException.class, () -> new Event("id", "n", "d", "l", WHEN, -5));
        assertEquals(1, new Event("id", "n", "d", "l", WHEN, 1).getCapacity());
    }

    @Test
    @DisplayName("updateDetails replaces every field")
    void updateDetailsChangesValues() {
        LocalDateTime later = WHEN.plusDays(1);
        event.updateDetails("New", "New desc", "Cramton Auditorium", later, 250);
        assertEquals("New", event.getName());
        assertEquals("New desc", event.getDescription());
        assertEquals("Cramton Auditorium", event.getLocation());
        assertEquals(later, event.getDateTime());
        assertEquals(250, event.getCapacity());
        assertEquals(EventStatus.OPEN, event.getStatus());
    }

    @Test
    @DisplayName("A failed update leaves the event unchanged")
    void failedUpdateIsAtomic() {
        assertThrows(InvalidInputException.class,
                () -> event.updateDetails("Changed", "d", "l", WHEN, 0));
        assertEquals("Homecoming Concert", event.getName());
        assertEquals(100, event.getCapacity());
    }

    @Test
    @DisplayName("OPEN events can be closed; closing twice fails")
    void closeTransitions() {
        event.close();
        assertEquals(EventStatus.CLOSED, event.getStatus());
        assertFalse(event.isOpen());
        assertThrows(InvalidEventStateException.class, event::close);
    }

    @Test
    @DisplayName("Canceled events cannot be closed")
    void cannotCloseCanceled() {
        event.cancel();
        assertThrows(InvalidEventStateException.class, event::close);
        assertEquals(EventStatus.CANCELED, event.getStatus());
    }

    @Test
    @DisplayName("OPEN and CLOSED events can be canceled; canceling twice fails")
    void cancelTransitions() {
        event.cancel();
        assertEquals(EventStatus.CANCELED, event.getStatus());
        assertThrows(InvalidEventStateException.class, event::cancel);

        Event closed = new Event("EV-2", "n", "d", "l", WHEN, 1);
        closed.close();
        closed.cancel();
        assertEquals(EventStatus.CANCELED, closed.getStatus());
    }

    @Test
    @DisplayName("hasStarted is true at and after the start time (boundary)")
    void hasStarted() {
        assertFalse(event.hasStarted(WHEN.minusMinutes(1)));
        assertTrue(event.hasStarted(WHEN));
        assertTrue(event.hasStarted(WHEN.plusMinutes(1)));
    }

    @Test
    @DisplayName("Events are equal by ID only")
    void equalityById() {
        Event sameId = new Event("EV-1", "Other", "Other", "Other", WHEN.plusDays(3), 5);
        Event otherId = new Event("EV-9", "Homecoming Concert", "Annual concert", "Burr Gymnasium", WHEN, 100);
        assertEquals(event, sameId);
        assertEquals(event.hashCode(), sameId.hashCode());
        assertNotEquals(event, otherId);
        assertNotEquals(event, "EV-1");
        assertEquals(event, event);
        assertTrue(event.toString().contains("EV-1"));
    }
}