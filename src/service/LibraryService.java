package service;

import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import exception.LibraryException;
import model.Book;
import model.LendingRecord;
import model.Patron;
import designpattern.BookSearchStrategy;

public class LibraryService {
    private static final Logger LOGGER = Logger.getLogger(LibraryService.class.getName());

    private final Map<String, Book> books = new LinkedHashMap<>();
    private final Map<String, Patron> patrons = new LinkedHashMap<>();
    private final Map<String, LendingRecord> activeLoans = new LinkedHashMap<>();
    private final Map<String, Deque<Patron>> reservations = new LinkedHashMap<>();

    public void addBook(Book book) throws LibraryException {
        if (books.containsKey(book.getIsbn())) {
            throw new LibraryException("A book with this ISBN already exists");
        }
        books.put(book.getIsbn(), book);
        LOGGER.info("Added book: " + book);
    }

    public void removeBook(String isbn) throws LibraryException {
        Book book = requireBook(isbn);
        if (activeLoans.values().stream().anyMatch(record -> record.getBook().getIsbn().equals(isbn))) {
            throw new LibraryException("A borrowed copy cannot be removed");
        }
        books.remove(isbn);
        reservations.remove(isbn);
        LOGGER.info("Removed book: " + isbn);
    }

    public void updateBook(String isbn, String title, String author, int publicationYear) throws LibraryException {
        requireBook(isbn).update(title, author, publicationYear);
        LOGGER.info("Updated book: " + isbn);
    }

    public void registerPatron(Patron patron) throws LibraryException {
        if (patrons.containsKey(patron.getPatronId())) {
            throw new LibraryException("A patron with this ID already exists");
        }
        patrons.put(patron.getPatronId(), patron);
        LOGGER.info("Registered patron: " + patron.getPatronId());
    }

    public void updatePatron(String patronId, String name, String email) throws LibraryException {
        requirePatron(patronId).update(name, email);
        LOGGER.info("Updated patron: " + patronId);
    }

    public LendingRecord checkout(String patronId, String isbn) throws LibraryException {
        return checkout(patronId, isbn, LocalDate.now());
    }

    public LendingRecord checkout(String patronId, String isbn, LocalDate checkoutDate) throws LibraryException {
        Patron patron = requirePatron(patronId);
        Book book = requireBook(isbn);
        String loanKey = loanKey(patronId, isbn);

        if (activeLoans.containsKey(loanKey)) {
            throw new LibraryException("Patron already borrowed this book");
        }
        try {
            book.decrementCopies();
        } catch (IllegalStateException exception) {
            throw new LibraryException("No copies are available");
        }

        LendingRecord record = new LendingRecord(patron, book, checkoutDate);
        activeLoans.put(loanKey, record);
        patron.addBorrowingRecord(record);
        LOGGER.info("Checked out " + isbn + " to " + patronId);
        return record;
    }

    public LendingRecord returnBook(String patronId, String isbn) throws LibraryException {
        Patron patron = requirePatron(patronId);
        Book book = requireBook(isbn);
        String loanKey = loanKey(patronId, isbn);
        LendingRecord record = activeLoans.remove(loanKey);
        if (record == null) {
            throw new LibraryException("No active loan found");
        }

        record.markReturned(LocalDate.now());
        book.incrementCopies();
        LOGGER.info("Returned " + isbn + " by " + patronId);

        Deque<Patron> queue = reservations.get(isbn);
        if (queue != null && !queue.isEmpty()) {
            Patron next = queue.removeFirst();
            next.onBookAvailable(isbn, book.getTitle());
        }
        return record;
    }

    public void reserveBook(String patronId, String isbn) throws LibraryException {
        Patron patron = requirePatron(patronId);
        requireBook(isbn);
        Deque<Patron> queue = reservations.computeIfAbsent(isbn, key -> new ArrayDeque<>());
        if (queue.contains(patron)) {
            throw new LibraryException("Patron already reserved this book");
        }
        queue.addLast(patron);
        LOGGER.info("Reserved " + isbn + " for " + patronId);
    }

    public void cancelReservation(String patronId, String isbn) throws LibraryException {
        Patron patron = requirePatron(patronId);
        Deque<Patron> queue = reservations.get(isbn);
        if (queue == null || !queue.remove(patron)) {
            throw new LibraryException("No reservation found");
        }
    }

    public List<Book> search(BookSearchStrategy strategy, String query) throws LibraryException {
        if (strategy == null) {
            throw new LibraryException("Search strategy is required");
        }
        return strategy.search(new ArrayList<>(books.values()), query);
    }

    public Book requireBook(String isbn) throws LibraryException {
        Book book = books.get(isbn);
        if (book == null) {
            throw new LibraryException("Book not found: " + isbn);
        }
        return book;
    }

    public Patron requirePatron(String patronId) throws LibraryException {
        Patron patron = patrons.get(patronId);
        if (patron == null) {
            throw new LibraryException("Patron not found: " + patronId);
        }
        return patron;
    }

    public List<Book> getInventory() {
        return List.copyOf(books.values());
    }

    public List<Patron> getPatrons() {
        return List.copyOf(patrons.values());
    }

    public List<LendingRecord> getActiveLoans() {
        return List.copyOf(activeLoans.values());
    }

    private String loanKey(String patronId, String isbn) {
        return patronId + "|" + isbn;
    }
}
