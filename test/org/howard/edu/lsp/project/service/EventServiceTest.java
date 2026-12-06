package org.howard.edu.lsp.project.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.howard.edu.lsp.project.EventRegistrationSystem;
import org.howard.edu.lsp.project.TestClock;
import org.howard.edu.lsp.project.exception.DuplicateEventException;
import org.howard.edu.lsp.project.exception.EventNotFoundException;
import org.howard.edu.lsp.project.exception.InvalidEventStateException;
import org.howard.edu.lsp.project.exception.InvalidInputException;
import org.howard.edu.lsp.project.model.Event;
import org.howard.edu.lsp.project.model.EventStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link EventService}: requirements 1&ndash;5.
 */
class EventServiceTest {

    private static final LocalDateTime NEXT_WEEK = TestClock.START.plusDays(7);

    private TestClock clock;
    private EventRegistrationSystem system;
    private EventService events;

    /** Builds a fresh system before each test. */
    @BeforeEach
    void setUp() {
        clock = new TestClock();
        system = new EventRegistrationSystem(clock);
        events = system.events();
    }

    /**
     * Creates a sample event with the given ID and capacity.
     *
     * @param id event ID
     * @param capacity event capacity
     * @return the created event
     */
    private Event create(String id, int capacity) {
        return events.createEvent(id, "Yardfest", "Homecoming festival", "The Yard", NEXT_WEEK, capacity);
    }

    // ---- Requirement 1: create ----

    @Test
    @DisplayName("createEvent stores an OPEN event")
    void createEvent() {
        Event e = create("EV-1", 50);
        assertEquals(EventStatus.OPEN, e.getStatus());
        assertSame(e, events.getEvent("EV-1"));
        assertEquals(1, events.getAllEvents().size());
    }

    @Test
    @DisplayName("Duplicate event IDs are rejected")
    void duplicateIdRejected() {
        create("EV-1", 50);
        DuplicateEventException ex = assertThrows(DuplicateEventException.class, () -> create("EV-1", 10));
        assertTrue(ex.getMessage().contains("EV-1"));
        assertEquals(50, events.getEvent("EV-1").getCapacity(), "original event unchanged");
        assertThrows(DuplicateEventException.class, () -> create(" EV-1 ", 10), "IDs are compared after trimming");
    }

    @Test
    @DisplayName("Events must be scheduled in the future (boundary at now)")
    void createRequiresFutureDate() {
        assertThrows(InvalidInputException.class,
                () -> events.createEvent("EV-1", "n", "d", "l", TestClock.START, 5));
        assertThrows(InvalidInputException.class,
                () -> events.createEvent("EV-1", "n", "d", "l", TestClock.START.minusDays(1), 5));
        assertNotNull(events.createEvent("EV-1", "n", "d", "l", TestClock.START.plusMinutes(1), 5));
    }

    @Test
    @DisplayName("Invalid input on create is rejected and nothing is stored")
    void createRejectsInvalidInput() {
        assertThrows(InvalidInputException.class, () -> create("EV-1", 0));
        assertThrows(InvalidInputException.class, () -> events.createEvent("EV-1", "", "d", "l", NEXT_WEEK, 5));
        assertTrue(events.getAllEvents().isEmpty());
    }

    // ---- Requirement 2: retrieve ----

    @Test
    @DisplayName("Unknown event IDs raise EventNotFoundException")
    void getUnknownEvent() {
        assertThrows(EventNotFoundException.class, () -> events.getEvent("nope"));
        assertThrows(EventNotFoundException.class, () -> events.getEvent(null));
    }

    @Test
    @DisplayName("Events can be listed in creation order and filtered by status")
    void listAndFilter() {
        Event a = create("A", 5);
        Event b = create("B", 5);
        Event c = create("C", 5);
        events.closeEvent("B");
        events.cancelEvent("C");
        assertEquals(List.of(a, b, c), events.getAllEvents());
        assertEquals(List.of(a), events.getEventsByStatus(EventStatus.OPEN));
        assertEquals(List.of(b), events.getEventsByStatus(EventStatus.CLOSED));
        assertEquals(List.of(c), events.getEventsByStatus(EventStatus.CANCELED));
    }

    // ---- Requirement 3: modify before the event date ----

    @Test
    @DisplayName("Events can be modified before the event date")
    void updateBeforeDate() {
        create("EV-1", 50);
        LocalDateTime newDate = NEXT_WEEK.plusDays(1);
        Event updated = events.updateEvent("EV-1", "Yardfest 2026", "Bigger", "Howard Theatre", newDate, 75);
        assertEquals("Yardfest 2026", updated.getName());
        assertEquals("Bigger", updated.getDescription());
        assertEquals("Howard Theatre", updated.getLocation());
        assertEquals(newDate, updated.getDateTime());
        assertEquals(75, updated.getCapacity());
    }

    @Test
    @DisplayName("Events cannot be modified once the event date arrives")
    void updateAfterDateRejected() {
        create("EV-1", 50);
        clock.advance(Duration.ofDays(7)); // now == event start
        assertThrows(InvalidEventStateException.class,
                () -> events.updateEvent("EV-1", "n", "d", "l", NEXT_WEEK.plusDays(1), 50));
        assertEquals("Yardfest", events.getEvent("EV-1").getName());
    }

    @Test
    @DisplayName("Events can still be modified one minute before they start (boundary)")
    void updateJustBeforeStart() {
        create("EV-1", 50);
        clock.advance(Duration.ofDays(7).minusMinutes(1));
        assertEquals("Renamed",
                events.updateEvent("EV-1", "Renamed", "d", "l", NEXT_WEEK, 50).getName());
    }

    @Test
    @DisplayName("An event cannot be moved into the past")
    void updateToPastDateRejected() {
        create("EV-1", 50);
        assertThrows(InvalidInputException.class,
                () -> events.updateEvent("EV-1", "n", "d", "l", TestClock.START.minusHours(1), 50));
    }

    @Test
    @DisplayName("Canceled events cannot be modified")
    void updateCanceledRejected() {
        create("EV-1", 50);
        events.cancelEvent("EV-1");
        assertThrows(InvalidEventStateException.class,
                () -> events.updateEvent("EV-1", "n", "d", "l", NEXT_WEEK, 50));
    }

    @Test
    @DisplayName("Capacity cannot drop below current registrations, but may equal it")
    void updateCapacityBelowRegistrations() {
        create("EV-1", 5);
        system.attendees().createAttendee("A1", "A", "One", "a1@howard.edu");
        system.attendees().createAttendee("A2", "A", "Two", "a2@howard.edu");
        system.registrations().register("A1", "EV-1");
        system.registrations().register("A2", "EV-1");

        assertThrows(InvalidEventStateException.class,
                () -> events.updateEvent("EV-1", "n", "d", "l", NEXT_WEEK, 1));
        assertEquals(2, events.updateEvent("EV-1", "n", "d", "l", NEXT_WEEK, 2).getCapacity());
        assertEquals(0, events.getAvailableSeats("EV-1"));
    }

    @Test
    @DisplayName("The capacity check still applies when the ID is passed with extra spaces")
    void updateCapacityCheckIgnoresSpacesInId() {
        create("EV-1", 5);
        system.attendees().createAttendee("A1", "A", "One", "a1@howard.edu");
        system.attendees().createAttendee("A2", "A", "Two", "a2@howard.edu");
        system.registrations().register("A1", "EV-1");
        system.registrations().register("A2", "EV-1");
        assertThrows(InvalidEventStateException.class,
                () -> events.updateEvent(" EV-1 ", "n", "d", "l", NEXT_WEEK, 1));
    }

    @Test
    @DisplayName("Invalid values on update are rejected")
    void updateInvalidInput() {
        create("EV-1", 5);
        assertThrows(InvalidInputException.class, () -> events.updateEvent("EV-1", "n", "d", "l", NEXT_WEEK, 0));
        assertThrows(InvalidInputException.class, () -> events.updateEvent("EV-1", "n", "d", "l", null, 5));
        assertThrows(EventNotFoundException.class, () -> events.updateEvent("X", "n", "d", "l", NEXT_WEEK, 5));
    }

    // ---- Requirement 4: close ----

    @Test
    @DisplayName("closeEvent sets status to CLOSED")
    void closeEvent() {
        create("EV-1", 5);
        assertEquals(EventStatus.CLOSED, events.closeEvent("EV-1").getStatus());
        assertThrows(InvalidEventStateException.class, () -> events.closeEvent("EV-1"));
        assertThrows(EventNotFoundException.class, () -> events.closeEvent("X"));
    }

    // ---- Requirement 5: cancel ----

    @Test
    @DisplayName("cancelEvent sets status to CANCELED")
    void cancelEvent() {
        create("EV-1", 5);
        assertEquals(EventStatus.CANCELED, events.cancelEvent("EV-1").getStatus());
        assertThrows(InvalidEventStateException.class, () -> events.cancelEvent("EV-1"));
        assertThrows(EventNotFoundException.class, () -> events.cancelEvent("X"));
    }

    // ---- Seat counting ----

    @Test
    @DisplayName("Available seats equals capacity when nobody is registered")
    void availableSeatsEmpty() {
        create("EV-1", 7);
        assertEquals(0, events.countActiveRegistrations("EV-1"));
        assertEquals(7, events.getAvailableSeats("EV-1"));
        assertThrows(EventNotFoundException.class, () -> events.getAvailableSeats("X"));
    }
}