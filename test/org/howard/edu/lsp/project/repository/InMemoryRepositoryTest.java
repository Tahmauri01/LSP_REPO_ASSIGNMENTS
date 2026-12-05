package org.howard.edu.lsp.project.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.howard.edu.lsp.project.model.Attendee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link InMemoryRepository}.
 */
class InMemoryRepositoryTest {

    private InMemoryRepository<Attendee> repo;
    private final Attendee a1 = new Attendee("A1", "Ta-Nehisi", "Coates", "tc@howard.edu");
    private final Attendee a2 = new Attendee("A2", "Kamala", "Harris", "kh@howard.edu");

    /** Creates an empty repository before each test. */
    @BeforeEach
    void setUp() {
        repo = new InMemoryRepository<>();
    }

    @Test
    void startsEmpty() {
        assertEquals(0, repo.size());
        assertTrue(repo.findAll().isEmpty());
        assertTrue(repo.findById("A1").isEmpty());
        assertFalse(repo.exists("A1"));
    }

    @Test
    void addAndFind() {
        assertTrue(repo.add(a1));
        assertEquals(1, repo.size());
        assertTrue(repo.exists("A1"));
        assertSame(a1, repo.findById("A1").orElseThrow());
        assertSame(a1, repo.findById("  A1 ").orElseThrow(), "lookup ignores surrounding spaces");
    }

    @Test
    void addRejectsDuplicateIdAndNull() {
        repo.add(a1);
        Attendee sameId = new Attendee("A1", "X", "Y", "xy@howard.edu");
        assertFalse(repo.add(sameId));
        assertFalse(repo.add(null));
        assertEquals(1, repo.size());
        assertSame(a1, repo.findById("A1").orElseThrow(), "original is kept");
    }

    @Test
    void nullIdLookupsAreSafe() {
        assertTrue(repo.findById(null).isEmpty());
        assertFalse(repo.exists(null));
    }

    @Test
    void findAllKeepsInsertionOrderAndIsUnmodifiable() {
        repo.add(a2);
        repo.add(a1);
        List<Attendee> all = repo.findAll();
        assertEquals(List.of(a2, a1), all);
        assertThrows(UnsupportedOperationException.class, () -> all.add(a1));
    }

    @Test
    void findWhereFilters() {
        repo.add(a1);
        repo.add(a2);
        assertEquals(List.of(a2), repo.findWhere(a -> a.getLastName().equals("Harris")));
        assertTrue(repo.findWhere(a -> false).isEmpty());
    }
}
