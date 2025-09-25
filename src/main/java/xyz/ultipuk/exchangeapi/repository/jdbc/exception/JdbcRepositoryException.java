package xyz.ultipuk.exchangeapi.repository.jdbc.exception;

import java.sql.SQLException;

public class JdbcRepositoryException extends RuntimeException {
    public JdbcRepositoryException(String message) {
        super(message);
    }

    public JdbcRepositoryException(SQLException e) {
        super(e.getMessage());
    }
}
