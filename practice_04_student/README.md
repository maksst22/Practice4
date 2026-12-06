# Практическая работа 4: библиотека в базе данных

Откройте методичку «Библиотека в базе данных: JDBC и H2» и выполняйте шаги по порядку.

| Папка или файл | Содержимое |
|---|---|
| `library-db/` | Maven-проект: подключение к H2, таблицы, меню, `LibraryRepository` с шестью `TODO` |
| `library-db/src/main/resources/schema.sql` | Таблицы `book`, `reader`, `loan` |
| `library-db/src/test/java/library/` | Тесты: по одному классу на шаг, от `Step1AddBookTest` до `Step6ActiveLoansTest` |

Из папки `library-db` в PowerShell (JDK 25):

```powershell
.\mvnw.cmd test '-Dtest=Step1AddBookTest'
.\mvnw.cmd -q compile exec:java
```

Первая команда запускает тесты шага 1, вторая открывает меню программы. На Linux и macOS используйте `./mvnw`. Первая сборка загружает зависимости из интернета.

До начала работы тесты падают с сообщениями `TODO шаг N: метод`. Изменять тесты, схему и готовые классы не нужно.
