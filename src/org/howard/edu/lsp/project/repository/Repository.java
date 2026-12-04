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

public class Repository {
    
}
