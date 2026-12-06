package library;

/** Книгу нельзя выдать: она уже у читателя. */
public class BookUnavailableException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public BookUnavailableException(long bookId) {
        super("Книга " + bookId + " уже выдана");
    }
}
