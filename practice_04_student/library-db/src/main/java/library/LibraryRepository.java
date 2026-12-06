package library;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Все запросы программы к базе. Методы с TODO напишите по шагам методички. */
public final class LibraryRepository {
    private final Connection connection;

    public LibraryRepository(Connection connection) {
        this.connection = Objects.requireNonNull(connection);
    }

    /** Готовый пример (шаг 0): все книги по названию. */
    public List<Book> allBooks() throws SQLException {
        String sql = "SELECT id, title, author, published_year "
                + "FROM book ORDER BY title, id";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            List<Book> result = new ArrayList<>();
            while (rows.next()) {
                result.add(toBook(rows));
            }
            return result;
        }
    }

    /** Готовый пример: все читатели по имени. Устроен так же, как allBooks. */
    public List<Reader> allReaders() throws SQLException {
        String sql = "SELECT id, name FROM reader ORDER BY name, id";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            List<Reader> result = new ArrayList<>();
            while (rows.next()) {
                result.add(new Reader(rows.getLong("id"), rows.getString("name")));
            }
            return result;
        }
    }

    /**
     * Шаг 1. Добавляет книгу и возвращает id, который создала база.
     * Название и автор без пробелов по краям; пустые значения: IllegalArgumentException.
     */
    public long addBook(String title, String author, int year) throws SQLException {

        if (title == null || title.isBlank() ||
                author == null || author.isBlank()) {
            throw new IllegalArgumentException("Название и автор не могут быть пустыми");
        }

        title = title.trim();
        author = author.trim();

        String sql = """
            INSERT INTO book (title, author, published_year)
            VALUES (?, ?, ?)
            """;

        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, title);
            statement.setString(2, author);
            statement.setInt(3, year);

            statement.executeUpdate();

            try (ResultSet resultSet = statement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    return resultSet.getLong(1);
                }
            }
        }

        throw new SQLException("Не удалось получить ID добавленной книги");
    }

    /** Шаг 2. Книги, в названии которых есть text без учёта регистра; порядок как в allBooks. */
    public List<Book> findByTitle(String text) throws SQLException {
        String sql = """
            SELECT id, title, author, published_year
            FROM book
            WHERE LOWER(title) LIKE ?
            ORDER BY title, id
            """;

        String pattern = "%" + text.strip().toLowerCase(Locale.ROOT) + "%";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, pattern);

            try (ResultSet rows = statement.executeQuery()) {
                List<Book> result = new ArrayList<>();

                while (rows.next()) {
                    result.add(toBook(rows));
                }

                return result;
            }
        }
    }

    /** Шаг 3. Добавляет читателя и возвращает его id. Пустое имя: IllegalArgumentException. */
    public long addReader(String name) throws SQLException {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя читателя не может быть пустым");
        }

        name = name.trim();

        String sql = """
            INSERT INTO reader (name)
            VALUES (?)
            """;

        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, name);
            statement.executeUpdate();

            try (ResultSet resultSet = statement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    return resultSet.getLong(1);
                }
            }
        }

        throw new SQLException("Не удалось получить ID добавленного читателя");
    }

    /**
     * Шаг 4. Выдаёт книгу читателю и возвращает id выдачи.
     * Книга уже выдана: BookUnavailableException. Нет такой книги или читателя: SQLException от внешнего ключа.
     */
    public long lendBook(long bookId, long readerId, LocalDate loanDate) throws SQLException {

        String checkSql = """
            SELECT
                EXISTS (SELECT 1 FROM book WHERE id = ?) AS book_exists,
                EXISTS (SELECT 1 FROM reader WHERE id = ?) AS reader_exists
            """;

        try (PreparedStatement check = connection.prepareStatement(checkSql)) {
            check.setLong(1, bookId);
            check.setLong(2, readerId);

            try (ResultSet rs = check.executeQuery()) {
                rs.next();

                if (!rs.getBoolean("book_exists") || !rs.getBoolean("reader_exists")) {
                    throw new SQLException("Книга или читатель не найдены");
                }
            }
        }

        String availabilitySql = """
            SELECT COUNT(*)
            FROM loan
            WHERE book_id = ? AND returned_date IS NULL
            """;

        try (PreparedStatement check = connection.prepareStatement(availabilitySql)) {
            check.setLong(1, bookId);

            try (ResultSet rs = check.executeQuery()) {
                rs.next();

                if (rs.getInt(1) > 0) {
                    throw new BookUnavailableException(bookId);
                }
            }
        }

        String sql = """
            INSERT INTO loan (book_id, reader_id, loan_date)
            VALUES (?, ?, ?)
            """;

        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setLong(1, bookId);
            statement.setLong(2, readerId);
            statement.setDate(3, java.sql.Date.valueOf(loanDate));

            statement.executeUpdate();

            try (ResultSet resultSet = statement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    return resultSet.getLong(1);
                }
            }
        }

        throw new SQLException("Не удалось получить ID выдачи");
    }

    /** Шаг 5. Отмечает возврат: дата у невозвращённой выдачи этой книги. Книга не выдана: false. */

    public boolean returnBook(long loanId, LocalDate returnDate) throws SQLException {
        String sql = """
            UPDATE loan
            SET returned_date = ?
            WHERE id = ? AND returned_date IS NULL
            """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, java.sql.Date.valueOf(returnDate));
            statement.setLong(2, loanId);

            int affectedRows = statement.executeUpdate();

            return affectedRows > 0;
        }
    }


    /** Шаг 6. Невозвращённые выдачи: название книги, имя читателя, дата; порядок по дате, затем по id выдачи. */

    public List<LoanView> activeLoans() throws SQLException {
        String sql = """
            SELECT
                book.title AS book_title,
                reader.name AS reader_name,
                loan.loan_date AS loan_date
            FROM loan
            JOIN book ON loan.book_id = book.id
            JOIN reader ON loan.reader_id = reader.id
            WHERE loan.returned_date IS NULL
            ORDER BY loan.loan_date, loan.id
            """;

        List<LoanView> loans = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                loans.add(new LoanView(
                        resultSet.getString("book_title"),
                        resultSet.getString("reader_name"),
                        resultSet.getDate("loan_date").toLocalDate()
                ));
            }
        }

        return loans;
    }


    /** Готовая проверка: текст без пробелов по краям или IllegalArgumentException для пустого. */
    private static String required(String value, String field) {
        String clean = value == null ? "" : value.strip();
        if (clean.isEmpty()) {
            throw new IllegalArgumentException(field + " не может быть пустым");
        }
        return clean;
    }

    /** Готовый помощник: книга из текущей строки результата. */
    private static Book toBook(ResultSet rows) throws SQLException {
        return new Book(rows.getLong("id"), rows.getString("title"), rows.getString("author"),
                rows.getInt("published_year"));
    }
}
