package library;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Шаг 4: lendBook")
class Step4LendBookTest extends LibraryTestBase {
    private static final LocalDate DAY = LocalDate.of(2026, 10, 20);
    private long book;
    private long reader;

    @BeforeEach
    void data() throws SQLException {
        book = insertBook("Война и мир", "Лев Толстой", 1869);
        reader = insertReader("Анна");
    }

    @Test
    @DisplayName("Выдача записывается с датой и пустой датой возврата")
    void lendsBook() throws SQLException {
        long loan = library.lendBook(book, reader, DAY);
        assertEquals(1, number("SELECT COUNT(*) FROM loan WHERE id = ? AND book_id = ? AND reader_id = ? "
                + "AND loan_date = DATE '2026-10-20' AND returned_date IS NULL", loan, book, reader));
    }

    @Test
    @DisplayName("Выданную книгу нельзя выдать ещё раз")
    void secondLoanRejected() throws SQLException {
        library.lendBook(book, reader, DAY);
        long boris = insertReader("Борис");
        assertThrows(BookUnavailableException.class, () -> library.lendBook(book, boris, DAY));
        assertEquals(1, activeLoanCount());
    }

    @Test
    @DisplayName("Возвращённую книгу можно выдать снова")
    void lendsAgainAfterReturn() throws SQLException {
        insertLoan(book, reader, LocalDate.of(2026, 10, 1));
        update("UPDATE loan SET returned_date = DATE '2026-10-10' WHERE book_id = ?", book);
        library.lendBook(book, reader, DAY);
        assertEquals(1, activeLoanCount());
    }

    @Test
    @DisplayName("Несуществующая книга или читатель: ошибка базы, выдача не записана")
    void unknownBookOrReader() throws SQLException {
        assertThrows(SQLException.class, () -> library.lendBook(999, reader, DAY));
        assertThrows(SQLException.class, () -> library.lendBook(book, 999, DAY));
        assertEquals(0, number("SELECT COUNT(*) FROM loan"));
    }
}
