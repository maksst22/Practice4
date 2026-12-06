package library;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Шаг 6: activeLoans")
class Step6ActiveLoansTest extends LibraryTestBase {
    @Test
    @DisplayName("Нет выдач: пустой список")
    void empty() throws SQLException {
        insertBook("Война и мир", "Лев Толстой", 1869);
        assertEquals(List.of(), library.activeLoans());
    }

    @Test
    @DisplayName("Название книги и имя читателя из других таблиц, порядок по дате")
    void joinsTables() throws SQLException {
        long war = insertBook("Война и мир", "Лев Толстой", 1869);
        long souls = insertBook("Мёртвые души", "Николай Гоголь", 1842);
        long anna = insertReader("Анна");
        long boris = insertReader("Борис");
        insertLoan(souls, boris, LocalDate.of(2026, 10, 22));
        insertLoan(war, anna, LocalDate.of(2026, 10, 20));
        assertEquals(List.of(
                new LoanView("Война и мир", "Анна", LocalDate.of(2026, 10, 20)),
                new LoanView("Мёртвые души", "Борис", LocalDate.of(2026, 10, 22))), library.activeLoans());
    }

    @Test
    @DisplayName("Возвращённые выдачи не показываются")
    void skipsReturned() throws SQLException {
        long war = insertBook("Война и мир", "Лев Толстой", 1869);
        long souls = insertBook("Мёртвые души", "Николай Гоголь", 1842);
        long anna = insertReader("Анна");
        insertLoan(war, anna, LocalDate.of(2026, 10, 20));
        insertLoan(souls, anna, LocalDate.of(2026, 10, 21));
        update("UPDATE loan SET returned_date = DATE '2026-10-25' WHERE book_id = ?", war);
        assertEquals(List.of(new LoanView("Мёртвые души", "Анна", LocalDate.of(2026, 10, 21))), library.activeLoans());
    }
}
