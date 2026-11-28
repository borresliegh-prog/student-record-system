package com.srs.repository;

import com.srs.exception.DataPersistenceException;

import java.util.List;
import java.util.Optional;

/**
 * Generic persistence contract for domain entities.
 *
 * @param <T>  Entity type
 * @param <ID> Primary key type
 */
public interface Repository<T, ID> {
    void save(T entity) throws DataPersistenceException;

    void update(T entity) throws DataPersistenceException;

    Optional<T> findById(ID id) throws DataPersistenceException;

    List<T> findAll() throws DataPersistenceException;

    boolean deleteById(ID id) throws DataPersistenceException;
}
