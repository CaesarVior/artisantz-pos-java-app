package repository;

import java.sql.SQLException;

public interface CrudRepository<T> extends SearchableRepository<T> {
    void insert(T item) throws SQLException;

    void update(T item) throws SQLException;

    void delete(long id) throws SQLException;
}
