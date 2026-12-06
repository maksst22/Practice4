package library;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Общая часть тестов: каждый тест получает новую пустую базу в памяти.
 * Помощники ниже готовят данные обычным SQL, поэтому тест шага зависит только от метода этого шага.
 */
abstract class LibraryTestBase {
    protected Connection connection;
    protected LibraryRepository library;

    @BeforeEach
    void openDatabase() throws SQLException {
        connection = Database.open(Database.memoryUrl("library-" + UUID.randomUUID()));
        library = new LibraryRepository(connection);
    }

    @AfterEach
    void closeDatabase() throws SQLException {
        connection.close();
    }

    protected long insertBook(String title, String author, int year) throws SQLException {
        return insert("INSERT INTO book (title, author, published_year) VALUES (?, ?, ?)", title, author, year);
    }

    protected long insertReader(String name) throws SQLException {
        return insert("INSERT INTO reader (name) VALUES (?)", name);
    }

    /** Выдача без проверок метода lendBook: строка loan с пустой датой возврата. */
    protected void insertLoan(long bookId, long readerId, LocalDate date) throws SQLException {
        insert("INSERT INTO loan (book_id, reader_id, loan_date) VALUES (?, ?, ?)", bookId, readerId, Date.valueOf(date));
    }

    protected long activeLoanCount() throws SQLException {
        return number("SELECT COUNT(*) FROM loan WHERE returned_date IS NULL");
    }

    protected long number(String sql, Object... parameters) throws SQLException {
        try (PreparedStatement statement = prepare(sql, parameters);
             ResultSet rows = statement.executeQuery()) {
            rows.next();
            return rows.getLong(1);
        }
    }

    protected void update(String sql, Object... parameters) throws SQLException {
        try (PreparedStatement statement = prepare(sql, parameters)) {
            statement.executeUpdate();
        }
    }

    private long insert(String sql, Object... parameters) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 0; i < parameters.length; i++) {
                statement.setObject(i + 1, parameters[i]);
            }
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getLong(1);
            }
        }
    }

    private PreparedStatement prepare(String sql, Object... parameters) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        for (int i = 0; i < parameters.length; i++) {
            statement.setObject(i + 1, parameters[i]);
        }
        return statement;
    }
}
