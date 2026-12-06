package library;

import java.time.LocalDate;

/** Одна невозвращённая выдача: строки трёх таблиц, соединённые запросом. */
public record LoanView(String bookTitle, String readerName, LocalDate loanDate) {}
