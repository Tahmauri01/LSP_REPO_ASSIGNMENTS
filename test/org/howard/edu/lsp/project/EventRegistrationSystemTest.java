package org.howard.edu.lsp.project;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.howard.edu.lsp.project.exception.EventFullException;
import org.howard.edu.lsp.project.model.Attendee;
import org.howard.edu.lsp.project.model.EventStatus;
import org.howard.edu.lsp.project.model.Registration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * End-to-end scenarios that exercise the whole system through its facade.
 */
class EventRegistrationSystemTest {

    @Test
    @DisplayName("The default constructor wires a working system")
    void defaultConstructor() {
        EventRegistrationSystem system = new EventRegistrationSystem();
        assertNotNull(system.events());
        assertNotNull(system.attendees());
        assertNotNull(system.registrations());
        system.events().createEvent("E", "n", "d", "l", LocalDateTime.now().plusDays(1), 1);
        system.attendees().createAttendee("A", "f", "l", "a@howard.edu");
        assertTrue(system.registrations().register("A", "E").isActive());
    }

    @Test
    @DisplayName("Full lifecycle: create, register, query, close, cancel")
    void fullLifecycle() {
        EventRegistrationSystem system = new EventRegistrationSystem(new TestClock());
        system.events().createEvent("HC-26", "Homecoming Step Show", "Greek step show", "Burr Gymnasium",
                TestClock.START.plusDays(30), 3);
        Attendee a = system.attendees().createAttendee("A", "Ada", "Smith", "ada@bison.howard.edu");
        Attendee b = system.attendees().createAttendee("B", "Ben", "Jones", "ben@bison.howard.edu");

        Registration ra = system.registrations().register("A", "HC-26");
        system.registrations().register("B", "HC-26");
        assertEquals(List.of(a, b), system.registrations().getAttendeesForEvent("HC-26"));
        assertEquals(1, system.events().getAvailableSeats("HC-26"));

        system.registrations().cancelRegistration(ra.getId());
        assertEquals(2, system.events().getAvailableSeats("HC-26"));

        system.events().closeEvent("HC-26");
        assertEquals(EventStatus.CLOSED, system.events().getEvent("HC-26").getStatus());
        system.events().cancelEvent("HC-26");
        assertEquals(EventStatus.CANCELED, system.events().getEvent("HC-26").getStatus());
    }

    @Test
    @DisplayName("Concurrent registrations never exceed capacity")
    void concurrentRegistrationsRespectCapacity() throws InterruptedException {
        EventRegistrationSystem system = new EventRegistrationSystem(new TestClock());
        int capacity = 10;
        int students = 50;
        system.events().createEvent("POPULAR", "n", "d", "l", TestClock.START.plusDays(1), capacity);
        for (int i = 0; i < students; i++) {
            system.attendees().createAttendee("S" + i, "f", "l", "s" + i + "@howard.edu");
        }
        AtomicInteger full = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(8);
        for (int i = 0; i < students; i++) {
            String id = "S" + i;
            pool.submit(() -> {
                try {
                    system.registrations().register(id, "POPULAR");
                } catch (EventFullException e) {
                    full.incrementAndGet();
                }
            });
        }
        pool.shutdown();
        assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS));
        assertEquals(capacity, system.events().countActiveRegistrations("POPULAR"));
        assertEquals(students - capacity, full.get());
    }
}
