package library;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/** Готовое консольное меню. Вызывает методы LibraryRepository; база хранится в data/library.mv.db. */
public final class Main {
    private static final String MENU = """

            1 Книги           2 Найти книгу     3 Добавить книгу
            4 Читатели        5 Добавить читателя
            6 Выдать книгу    7 Вернуть книгу   8 Выданные книги
            0 Выход""";

    private Main() {}

    public static void main(String[] args) throws SQLException {
        try (Connection connection = Database.open(Database.fileUrl(Path.of("data")));
             Scanner input = new Scanner(System.in, StandardCharsets.UTF_8)) {
            LibraryRepository library = new LibraryRepository(connection);
            System.out.println("Библиотека. База: data/library.mv.db");
            while (true) {
                System.out.println(MENU);
                String choice = ask(input, "Команда");
                if (choice == null || choice.equals("0")) {
                    return;
                }
                try {
                    run(choice, input, library);
                } catch (UnsupportedOperationException exception) {
                    System.out.println("Метод ещё не написан: " + exception.getMessage());
                } catch (IllegalArgumentException | BookUnavailableException exception) {
                    System.out.println("Отклонено: " + exception.getMessage());
                } catch (SQLException exception) {
                    // Первая строка сообщения H2 без хвоста "; SQL statement:".
                    String message = exception.getMessage().lines().findFirst().orElse("");
                    System.out.println("Ошибка базы: " + message.replaceFirst(";\\s*SQL statement:$", ""));
                }
            }
        }
    }

    private static void run(String choice, Scanner input, LibraryRepository library) throws SQLException {
        switch (choice) {
            case "1" -> printBooks(library.allBooks());
            case "2" -> printBooks(library.findByTitle(text(input, "Часть названия")));
            case "3" -> {
                String title = text(input, "Название");
                String author = text(input, "Автор");
                int year = number(input, "Год");
                System.out.println("Добавлена книга id " + library.addBook(title, author, year));
            }
            case "4" -> {
                List<Reader> readers = library.allReaders();
                if (readers.isEmpty()) {
                    System.out.println("Читателей нет");
                }
                for (Reader reader : readers) {
                    System.out.printf("%4d  %s%n", reader.id(), reader.name());
                }
            }
            case "5" -> System.out.println("Добавлен читатель id " + library.addReader(text(input, "Имя")));
            case "6" -> {
                long bookId = number(input, "id книги");
                long readerId = number(input, "id читателя");
                long loanId = library.lendBook(bookId, readerId, LocalDate.now());
                System.out.println("Выдача id " + loanId);
            }
            case "7" -> {
                boolean returned = library.returnBook(number(input, "id книги"), LocalDate.now());
                System.out.println(returned ? "Книга возвращена" : "Эта книга не выдана");
            }
            case "8" -> {
                List<LoanView> loans = library.activeLoans();
                if (loans.isEmpty()) {
                    System.out.println("Все книги на полках");
                }
                for (LoanView loan : loans) {
                    System.out.printf("%s  %s  %s%n", loan.loanDate(), loan.readerName(), loan.bookTitle());
                }
            }
            default -> System.out.println("Нет такой команды");
        }
    }

    private static void printBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("Книг не найдено");
        }
        for (Book book : books) {
            System.out.printf("%4d  %s, %s (%d)%n", book.id(), book.title(), book.author(), book.year());
        }
    }

    private static String ask(Scanner input, String prompt) {
        System.out.print(prompt + ": ");
        return input.hasNextLine() ? input.nextLine().strip() : null;
    }

    private static String text(Scanner input, String prompt) {
        String value = ask(input, prompt);
        return value == null ? "" : value;
    }

    private static int number(Scanner input, String prompt) {
        try {
            return Integer.parseInt(text(input, prompt));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Нужно целое число");
        }
    }
}
