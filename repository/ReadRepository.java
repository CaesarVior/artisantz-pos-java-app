package repository;

import java.sql.SQLException;
import java.util.List;

public interface ReadRepository<T> {
    List<T> findAll() throws SQLException;
}
