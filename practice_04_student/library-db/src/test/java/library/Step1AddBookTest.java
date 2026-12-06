package library;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Шаг 1: addBook")
class Step1AddBookTest extends LibraryTestBase {
    @Test
    @DisplayName("Книга сохраняется и возвращается её id")
    void savesBook() throws SQLException {
        long id = library.addBook("Мастер и Маргарита", "Михаил Булгаков", 1967);
        assertEquals(List.of(new Book(id, "Мастер и Маргарита", "Михаил Булгаков", 1967)), library.allBooks());
    }

    @Test
    @DisplayName("У двух книг разные id, вторая больше первой")
    void generatesNewIds() throws SQLException {
        long first = library.addBook("Война и мир", "Лев Толстой", 1869);
        long second = library.addBook("Мёртвые души", "Николай Гоголь", 1842);
        assertTrue(second > first, "id создаёт база: " + first + ", " + second);
        assertEquals(2, library.allBooks().size());
    }

    @Test
    @DisplayName("Пробелы по краям убираются")
    void stripsText() throws SQLException {
        long id = library.addBook("  Война и мир ", " Лев Толстой  ", 1869);
        assertEquals(new Book(id, "Война и мир", "Лев Толстой", 1869), library.allBooks().get(0));
    }

    @Test
    @DisplayName("Пустое название или автор: IllegalArgumentException, книга не добавлена")
    void rejectsBlankText() throws SQLException {
        assertThrows(IllegalArgumentException.class, () -> library.addBook("  ", "Лев Толстой", 1869));
        assertThrows(IllegalArgumentException.class, () -> library.addBook("Война и мир", "", 1869));
        assertEquals(List.of(), library.allBooks());
    }

    @Test
    @DisplayName("Кавычки в названии сохраняются как текст")
    void keepsQuotes() throws SQLException {
        long id = library.addBook("Don't Panic'); DROP TABLE book; --", "Автор", 2000);
        assertEquals("Don't Panic'); DROP TABLE book; --", library.allBooks().get(0).title());
        assertEquals(id, library.allBooks().get(0).id());
    }
}
