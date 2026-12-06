package org.howard.edu.lsp.project.repository;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import org.howard.edu.lsp.project.model.Identifiable;

/**
 * Storage abstraction for domain objects that have a unique identifier.
 *
 * <p>The services depend only on this interface, so the in-memory
 * implementation used for tests can be replaced by a database-backed one
 * (for example Azure SQL Database) without changing any business logic.</p>
 *
 * @param <T> the type of object stored
 */
public interface Repository<T extends Identifiable> {

    /**
     * Stores a new object.
     *
     * @param item the object to store
     * @return {@code true} if it was added, {@code false} if an object with the
     *         same identifier already exists (nothing is changed in that case)
     */
    boolean add(T item);

    /**
     * Looks up an object by identifier.
     *
     * @param id the identifier
     * @return the object, or an empty {@code Optional} if none exists
     */
    Optional<T> findById(String id);

    /**
     * Indicates whether an object with the given identifier exists.
     *
     * @param id the identifier
     * @return {@code true} if it exists
     */
    boolean exists(String id);

    /**
     * Returns every stored object in insertion order.
     *
     * @return an unmodifiable list of objects
     */
    List<T> findAll();

    /**
     * Returns every stored object that satisfies a condition, in insertion order.
     *
     * @param condition the condition to test
     * @return an unmodifiable list of matching objects
     */
    List<T> findWhere(Predicate<T> condition);

    /**
     * Returns the number of stored objects.
     *
     * @return the count
     */
    int size();
}