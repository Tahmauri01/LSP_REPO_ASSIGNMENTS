package org.howard.edu.lsp.project.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.howard.edu.lsp.project.exception.AttendeeNotFoundException;
import org.howard.edu.lsp.project.exception.DuplicateAttendeeException;
import org.howard.edu.lsp.project.exception.InvalidInputException;
import org.howard.edu.lsp.project.model.Attendee;
import org.howard.edu.lsp.project.repository.InMemoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link AttendeeService}: requirements 6&ndash;7.
 */
class AttendeeServiceTest {

    private AttendeeService attendees;

    /** Creates an empty service before each test. */
    @BeforeEach
    void setUp() {
        attendees = new AttendeeService(new InMemoryRepository<>());
    }

    @Test
    void createAndRetrieveAttendee() {
        Attendee created = attendees.createAttendee("@02900001", "Chadwick", "Boseman", "cb@bison.howard.edu");
        Attendee found = attendees.getAttendee("@02900001");
        assertSame(created, found);
        assertEquals("Chadwick Boseman", found.getFullName());
        assertEquals("cb@bison.howard.edu", found.getEmail());
    }

    @Test
    void duplicateAttendeeIdRejected() {
        attendees.createAttendee("A1", "First", "Person", "first@howard.edu");
        assertThrows(DuplicateAttendeeException.class,
                () -> attendees.createAttendee("A1", "Second", "Person", "second@howard.edu"));
        assertEquals("First", attendees.getAttendee("A1").getFirstName());
        assertEquals(1, attendees.getAllAttendees().size());
    }

    @Test
    void invalidAttendeeNotStored() {
        assertThrows(InvalidInputException.class, () -> attendees.createAttendee("A1", "a", "b", "bad-email"));
        assertTrue(attendees.getAllAttendees().isEmpty());
    }

    @Test
    void unknownAttendeeRaisesException() {
        AttendeeNotFoundException ex = assertThrows(AttendeeNotFoundException.class,
                () -> attendees.getAttendee("missing"));
        assertTrue(ex.getMessage().contains("missing"));
    }

    @Test
    void listAllInCreationOrder() {
        Attendee a = attendees.createAttendee("A", "a", "a", "a@howard.edu");
        Attendee b = attendees.createAttendee("B", "b", "b", "b@howard.edu");
        assertEquals(List.of(a, b), attendees.getAllAttendees());
    }
}
