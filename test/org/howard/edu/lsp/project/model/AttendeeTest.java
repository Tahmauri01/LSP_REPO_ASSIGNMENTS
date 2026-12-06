package org.howard.edu.lsp.project.model;

import static org.junit.jupiter.api.Assertions.*;

import org.howard.edu.lsp.project.exception.InvalidInputException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Unit tests for {@link Attendee}.
 */
class AttendeeTest {

    @Test
    @DisplayName("A new attendee stores its details")
    void constructorStoresValues() {
        Attendee a = new Attendee("@02912345", "Toni", "Morrison", "toni.morrison@bison.howard.edu");
        assertEquals("@02912345", a.getId());
        assertEquals("Toni", a.getFirstName());
        assertEquals("Morrison", a.getLastName());
        assertEquals("Toni Morrison", a.getFullName());
        assertEquals("toni.morrison@bison.howard.edu", a.getEmail());
    }

    @Test
    @DisplayName("Email is trimmed and lower-cased")
    void emailNormalized() {
        Attendee a = new Attendee("A1", "Toni", "Morrison", "  Toni.M@Howard.EDU ");
        assertEquals("toni.m@howard.edu", a.getEmail());
    }

    @Test
    @DisplayName("Missing names or ID are rejected")
    void rejectsMissingValues() {
        assertThrows(InvalidInputException.class, () -> new Attendee(null, "a", "b", "a@b.edu"));
        assertThrows(InvalidInputException.class, () -> new Attendee("id", " ", "b", "a@b.edu"));
        assertThrows(InvalidInputException.class, () -> new Attendee("id", "a", null, "a@b.edu"));
        assertThrows(InvalidInputException.class, () -> new Attendee("id", "a", "b", null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"plainaddress", "no-at.howard.edu", "two@@howard.edu", "a@nodot", "has space@howard.edu"})
    @DisplayName("Malformed emails are rejected")
    void rejectsBadEmail(String email) {
        assertThrows(InvalidInputException.class, () -> new Attendee("id", "a", "b", email));
    }

    @Test
    @DisplayName("Attendees are equal by ID only")
    void equalityById() {
        Attendee a = new Attendee("A1", "Toni", "Morrison", "t@howard.edu");
        Attendee same = new Attendee("A1", "Other", "Person", "o@howard.edu");
        Attendee other = new Attendee("A2", "Toni", "Morrison", "t@howard.edu");
        assertEquals(a, same);
        assertEquals(a.hashCode(), same.hashCode());
        assertNotEquals(a, other);
        assertNotEquals(a, null);
        assertEquals(a, a);
        assertTrue(a.toString().contains("Toni Morrison"));
    }
}