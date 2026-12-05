package org.howard.edu.lsp.project.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.howard.edu.lsp.project.EventRegistrationSystem;
import org.howard.edu.lsp.project.TestClock;
import org.howard.edu.lsp.project.exception.AttendeeNotFoundException;
import org.howard.edu.lsp.project.exception.DuplicateRegistrationException;
import org.howard.edu.lsp.project.exception.EventFullException;
import org.howard.edu.lsp.project.exception.EventNotFoundException;
import org.howard.edu.lsp.project.exception.EventNotOpenException;
import org.howard.edu.lsp.project.exception.InvalidRegistrationStateException;
import org.howard.edu.lsp.project.exception.RegistrationNotFoundException;
import org.howard.edu.lsp.project.model.Attendee;
import org.howard.edu.lsp.project.model.Event;
import org.howard.edu.lsp.project.model.Registration;
import org.howard.edu.lsp.project.model.RegistrationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link RegistrationService}: requirements 8&ndash;11 and the
 * registration business rules.
 */
class RegistrationServiceTest {

    private TestClock clock;
    private EventRegistrationSystem system;
    private RegistrationService registrations;
    private Event concert;
    private Event lecture;
    private Attendee zora;
    private Attendee langston;

    /** Creates two events and two attendees before each test. */
    @BeforeEach
    void setUp() {
        clock = new TestClock();
        system = new EventRegistrationSystem(clock);
        registrations = system.registrations();
        LocalDateTime nextWeek = TestClock.START.plusDays(7);
        concert = system.events().createEvent("CONCERT", "Homecoming Concert", "Music", "Burr Gym", nextWeek, 2);
        lecture = system.events().createEvent("LECTURE", "Guest Lecture", "Talk", "Cramton", nextWeek, 100);
        zora = system.attendees().createAttendee("ZORA", "Zora", "Hurston", "zora@howard.edu");
        langston = system.attendees().createAttendee("LANGSTON", "Langston", "Hughes", "lh@howard.edu");
    }

    // ---- Requirement 8: register ----

    @Test
    @DisplayName("A valid registration is ACTIVE, timestamped and takes a seat")
    void registerSuccess() {
        Registration r = registrations.register("ZORA", "CONCERT");
        assertEquals(RegistrationStatus.ACTIVE, r.getStatus());
        assertSame(zora, r.getAttendee());
        assertSame(concert, r.getEvent());
        assertEquals(TestClock.START, r.getTimestamp());
        assertEquals("R-0001", r.getId());
        assertSame(r, registrations.getRegistration("R-0001"));
        assertEquals(1, system.events().getAvailableSeats("CONCERT"));
    }

    @Test
    @DisplayName("Registration IDs are unique and sequential")
    void registrationIdsUnique() {
        Registration r1 = registrations.register("ZORA", "CONCERT");
        Registration r2 = registrations.register("LANGSTON", "CONCERT");
        Registration r3 = registrations.register("ZORA", "LECTURE");
        assertEquals(List.of("R-0001", "R-0002", "R-0003"), List.of(r1.getId(), r2.getId(), r3.getId()));
    }

    @Test
    @DisplayName("Registering requires the attendee to exist")
    void registerUnknownAttendee() {
        assertThrows(AttendeeNotFoundException.class, () -> registrations.register("GHOST", "CONCERT"));
        assertEquals(2, system.events().getAvailableSeats("CONCERT"));
    }

    @Test
    @DisplayName("Registering requires the event to exist")
    void registerUnknownEvent() {
        assertThrows(EventNotFoundException.class, () -> registrations.register("ZORA", "NOPE"));
    }

    @Test
    @DisplayName("CLOSED events do not accept registrations")
    void registerClosedEvent() {
        system.events().closeEvent("CONCERT");
        assertThrows(EventNotOpenException.class, () -> registrations.register("ZORA", "CONCERT"));
        assertTrue(registrations.getAttendeesForEvent("CONCERT").isEmpty());
    }

    @Test
    @DisplayName("CANCELED events do not accept registrations")
    void registerCanceledEvent() {
        system.events().cancelEvent("CONCERT");
        assertThrows(EventNotOpenException.class, () -> registrations.register("ZORA", "CONCERT"));
    }

    @Test
    @DisplayName("An attendee cannot register twice for the same event")
    void duplicateRegistration() {
        registrations.register("ZORA", "CONCERT");
        assertThrows(DuplicateRegistrationException.class, () -> registrations.register("ZORA", "CONCERT"));
        assertEquals(1, system.events().countActiveRegistrations("CONCERT"));
    }

    @Test
    @DisplayName("The same attendee may register for different events")
    void sameAttendeeDifferentEvents() {
        registrations.register("ZORA", "CONCERT");
        registrations.register("ZORA", "LECTURE");
        assertEquals(List.of(concert, lecture), registrations.getEventsForAttendee("ZORA"));
    }

    @Test
    @DisplayName("Capacity is never exceeded: the last seat can be taken, one more cannot")
    void capacityBoundary() {
        system.attendees().createAttendee("THIRD", "Third", "Student", "third@howard.edu");
        registrations.register("ZORA", "CONCERT");
        registrations.register("LANGSTON", "CONCERT"); // fills capacity of 2
        assertEquals(0, system.events().getAvailableSeats("CONCERT"));
        assertThrows(EventFullException.class, () -> registrations.register("THIRD", "CONCERT"));
        assertEquals(2, system.events().countActiveRegistrations("CONCERT"));
    }

    @Test
    @DisplayName("When an attendee is already registered and the event is full, the duplicate error wins")
    void fullEventCheckedAfterDuplicate() {
        registrations.register("ZORA", "CONCERT");
        registrations.register("LANGSTON", "CONCERT");
        // Zora is both already registered and the event is full: duplicate is the more useful message.
        assertThrows(DuplicateRegistrationException.class, () -> registrations.register("ZORA", "CONCERT"));
    }

    // ---- Requirement 9: cancel registration ----

    @Test
    @DisplayName("Canceling a registration frees the seat for someone else")
    void cancelFreesCapacity() {
        system.attendees().createAttendee("THIRD", "Third", "Student", "third@howard.edu");
        Registration r = registrations.register("ZORA", "CONCERT");
        registrations.register("LANGSTON", "CONCERT");

        Registration canceled = registrations.cancelRegistration(r.getId());
        assertEquals(RegistrationStatus.CANCELED, canceled.getStatus());
        assertEquals(1, system.events().getAvailableSeats("CONCERT"));

        assertNotNull(registrations.register("THIRD", "CONCERT"));
        assertEquals(0, system.events().getAvailableSeats("CONCERT"));
    }

    @Test
    @DisplayName("An attendee may register again after canceling")
    void reRegisterAfterCancel() {
        Registration first = registrations.register("ZORA", "CONCERT");
        registrations.cancelRegistration(first.getId());
        clock.advance(Duration.ofHours(1));
        Registration second = registrations.register("ZORA", "CONCERT");
        assertNotEquals(first.getId(), second.getId());
        assertTrue(second.isActive());
        assertEquals(TestClock.START.plusHours(1), second.getTimestamp());
        assertEquals(List.of(zora), registrations.getAttendeesForEvent("CONCERT"));
    }

    @Test
    @DisplayName("A registration cannot be canceled twice; unknown IDs are rejected")
    void cancelErrors() {
        Registration r = registrations.register("ZORA", "CONCERT");
        registrations.cancelRegistration(r.getId());
        assertThrows(InvalidRegistrationStateException.class, () -> registrations.cancelRegistration(r.getId()));
        assertThrows(RegistrationNotFoundException.class, () -> registrations.cancelRegistration("R-9999"));
        assertThrows(RegistrationNotFoundException.class, () -> registrations.getRegistration("R-9999"));
    }

    // ---- Requirement 10: attendees for an event ----

    @Test
    @DisplayName("Attendees for an event lists only ACTIVE registrations, in order")
    void attendeesForEvent() {
        assertTrue(registrations.getAttendeesForEvent("CONCERT").isEmpty());
        Registration z = registrations.register("ZORA", "CONCERT");
        registrations.register("LANGSTON", "CONCERT");
        assertEquals(List.of(zora, langston), registrations.getAttendeesForEvent("CONCERT"));

        registrations.cancelRegistration(z.getId());
        assertEquals(List.of(langston), registrations.getAttendeesForEvent("CONCERT"));
        assertTrue(registrations.getAttendeesForEvent("LECTURE").isEmpty());
        assertThrows(EventNotFoundException.class, () -> registrations.getAttendeesForEvent("NOPE"));
    }

    // ---- Requirement 11: events for an attendee ----

    @Test
    @DisplayName("Events for an attendee lists only ACTIVE registrations, in order")
    void eventsForAttendee() {
        assertTrue(registrations.getEventsForAttendee("ZORA").isEmpty());
        registrations.register("ZORA", "LECTURE");
        Registration c = registrations.register("ZORA", "CONCERT");
        assertEquals(List.of(lecture, concert), registrations.getEventsForAttendee("ZORA"));
        assertEquals(2, registrations.getActiveRegistrationsForAttendee("ZORA").size());

        registrations.cancelRegistration(c.getId());
        assertEquals(List.of(lecture), registrations.getEventsForAttendee("ZORA"));
        assertTrue(registrations.getEventsForAttendee("LANGSTON").isEmpty());
        assertThrows(AttendeeNotFoundException.class, () -> registrations.getEventsForAttendee("NOPE"));
    }

    @Test
    @DisplayName("Registrations for a canceled event still appear in the attendee's list")
    void canceledEventStillListed() {
        registrations.register("ZORA", "CONCERT");
        system.events().cancelEvent("CONCERT");
        List<Event> mine = registrations.getEventsForAttendee("ZORA");
        assertEquals(1, mine.size());
        assertEquals("CANCELED", mine.get(0).getStatus().name());
    }
}
