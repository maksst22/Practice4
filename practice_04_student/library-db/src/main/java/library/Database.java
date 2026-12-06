package library;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Готовая часть: адрес базы, подключение и создание таблиц. */
public final class Database {
    private Database() {}

    /** База в файле: папка data, файл library.mv.db. Данные сохраняются между запусками. */
    public static String fileUrl(Path dataDirectory) {
        return "jdbc:h2:file:" + dataDirectory.toAbsolutePath().normalize().resolve("library");
    }

    /** Отдельная база в памяти для одного теста; исчезает после закрытия подключения. */
    public static String memoryUrl(String name) {
        return "jdbc:h2:mem:" + name;
    }

    /** Открывает подключение и создаёт отсутствующие таблицы; существующие данные не меняются. */
    public static Connection open(String url) throws SQLException {
        Connection connection = DriverManager.getConnection(url, "sa", "");
        try {
            createTables(connection);
            return connection;
        } catch (SQLException | RuntimeException exception) {
            connection.close();
            throw exception;
        }
    }

    private static void createTables(Connection connection) throws SQLException {
        String script = resource("/schema.sql");
        try (Statement statement = connection.createStatement()) {
            // Скрипт содержит только CREATE TABLE IF NOT EXISTS; точка с запятой разделяет команды.
            for (String sql : script.split(";")) {
                if (!sql.isBlank()) {
                    statement.execute(sql);
                }
            }
        }
    }

    private static String resource(String name) {
        try (InputStream input = Database.class.getResourceAsStream(name)) {
            if (input == null) {
                throw new IllegalStateException("Нет схемы " + name);
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}
