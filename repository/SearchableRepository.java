package repository;

import java.sql.SQLException;
import java.util.List;

public interface SearchableRepository<T> extends ReadRepository<T> {
    List<T> search(String keyword) throws SQLException;
}
