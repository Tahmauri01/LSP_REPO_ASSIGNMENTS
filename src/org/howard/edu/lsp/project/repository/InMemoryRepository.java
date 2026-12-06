package org.howard.edu.lsp.project.repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

import org.howard.edu.lsp.project.model.Identifiable;

/**
 * A {@link Repository} that keeps objects in memory, preserving insertion order.
 *
 * <p>Methods are synchronized so the repository is safe to share between
 * the threads of the web server.</p>
 *
 * @param <T> the type of object stored
 */
public class InMemoryRepository<T extends Identifiable> implements Repository<T> {

    /** Stored objects keyed by identifier, in insertion order. */
    private final Map<String, T> items = new LinkedHashMap<>();

    /**
     * Creates an empty repository.
     */
    public InMemoryRepository() {
        // nothing to initialize beyond the empty map
    }

    /** {@inheritDoc} */
    @Override
    public synchronized boolean add(T item) {
        if (item == null || items.containsKey(item.getId())) {
            return false;
        }
        items.put(item.getId(), item);
        return true;
    }

    /** {@inheritDoc} */
    @Override
    public synchronized Optional<T> findById(String id) {
        return Optional.ofNullable(id == null ? null : items.get(id.trim()));
    }

    /** {@inheritDoc} */
    @Override
    public synchronized boolean exists(String id) {
        return id != null && items.containsKey(id.trim());
    }

    /** {@inheritDoc} */
    @Override
    public synchronized List<T> findAll() {
        return List.copyOf(items.values());
    }

    /** {@inheritDoc} */
    @Override
    public synchronized List<T> findWhere(Predicate<T> condition) {
        return items.values().stream().filter(condition).toList();
    }

    /** {@inheritDoc} */
    @Override
    public synchronized int size() {
        return items.size();
    }
}