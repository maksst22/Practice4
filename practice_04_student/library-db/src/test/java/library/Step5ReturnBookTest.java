package library;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Шаг 5: returnBook")
class Step5ReturnBookTest extends LibraryTestBase {
    private long book;
    private long reader;

    @BeforeEach
    void data() throws SQLException {
        book = insertBook("Мёртвые души", "Николай Гоголь", 1842);
        reader = insertReader("Борис");
    }

    @Test
    @DisplayName("Возврат: true, у выдачи появляется дата возврата")
    void returnsBook() throws SQLException {
        insertLoan(book, reader, LocalDate.of(2026, 10, 20));
        assertTrue(library.returnBook(book, LocalDate.of(2026, 10, 27)));
        assertEquals(0, activeLoanCount());
        assertEquals(1, number("SELECT COUNT(*) FROM loan WHERE book_id = ? AND returned_date = DATE '2026-10-27'", book));
    }

    @Test
    @DisplayName("Книга не выдана: false, ничего не меняется")
    void notLent() throws SQLException {
        assertFalse(library.returnBook(book, LocalDate.of(2026, 10, 27)));
        assertEquals(0, number("SELECT COUNT(*) FROM loan"));
    }

    @Test
    @DisplayName("Второй возврат той же книги: false; дата первого возврата не меняется")
    void secondReturn() throws SQLException {
        insertLoan(book, reader, LocalDate.of(2026, 10, 20));
        assertTrue(library.returnBook(book, LocalDate.of(2026, 10, 27)));
        assertFalse(library.returnBook(book, LocalDate.of(2026, 11, 1)));
        assertEquals(1, number("SELECT COUNT(*) FROM loan WHERE returned_date = DATE '2026-10-27'"));
    }
}
