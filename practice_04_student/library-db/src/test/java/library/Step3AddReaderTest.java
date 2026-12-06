package library;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Шаг 3: addReader")
class Step3AddReaderTest extends LibraryTestBase {
    @Test
    @DisplayName("Читатель сохраняется и возвращается его id")
    void savesReader() throws SQLException {
        long anna = library.addReader("Анна");
        long boris = library.addReader(" Борис ");
        assertNotEquals(anna, boris);
        assertEquals(List.of(new Reader(anna, "Анна"), new Reader(boris, "Борис")), library.allReaders());
    }

    @Test
    @DisplayName("Пустое имя: IllegalArgumentException")
    void rejectsBlankName() throws SQLException {
        assertThrows(IllegalArgumentException.class, () -> library.addReader(" "));
        assertThrows(IllegalArgumentException.class, () -> library.addReader(null));
        assertEquals(List.of(), library.allReaders());
    }
}
