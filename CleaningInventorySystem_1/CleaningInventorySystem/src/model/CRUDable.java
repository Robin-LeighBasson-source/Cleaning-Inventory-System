package model;

import java.util.List;

/**
 * Generic contract implemented by every DAO in the system.
 * Demonstrates ABSTRACTION - callers work against this interface,
 * never against a concrete DAO implementation.
 */
public interface CRUDable<T> {
    T create(T entity) throws Exception;
    T read(int id) throws Exception;
    List<T> readAll() throws Exception;
    boolean update(T entity) throws Exception;
    boolean delete(int id) throws Exception;
    List<T> search(String keyword) throws Exception;
}
