package library;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Шаг 2: findByTitle")
class Step2FindByTitleTest extends LibraryTestBase {
    @BeforeEach
    void books() throws SQLException {
        insertBook("Мастер и Маргарита", "Михаил Булгаков", 1967);
        insertBook("Война и мир", "Лев Толстой", 1869);
        insertBook("Преступление и наказание", "Фёдор Достоевский", 1866);
        insertBook("Мёртвые души", "Николай Гоголь", 1842);
    }

    private List<String> titles(String text) throws SQLException {
        return library.findByTitle(text).stream().map(Book::title).toList();
    }

    @Test
    @DisplayName("Часть названия находит книгу")
    void findsPart() throws SQLException {
        assertEquals(List.of("Война и мир"), titles("мир"));
    }

    @Test
    @DisplayName("Регистр не важен")
    void ignoresCase() throws SQLException {
        assertEquals(List.of("Мастер и Маргарита"), titles("МАСТЕР"));
        assertEquals(List.of("Мёртвые души"), titles("мЁРТВые"));
    }

    @Test
    @DisplayName("Несколько совпадений идут по названию")
    void sortsByTitle() throws SQLException {
        assertEquals(List.of("Война и мир", "Мастер и Маргарита"), titles("и м"));
    }

    @Test
    @DisplayName("Нет совпадений: пустой список")
    void emptyResult() throws SQLException {
        assertEquals(List.of(), titles("Гарри Поттер"));
    }

    @Test
    @DisplayName("Текст с кавычкой остаётся значением, а не частью SQL")
    void parameterIsValue() throws SQLException {
        assertEquals(List.of(), titles("' OR '1' = '1"));
        assertEquals(4, library.allBooks().size());
    }
}
