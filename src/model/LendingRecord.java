package model;

import java.time.LocalDate;
import java.util.Objects;

public class LendingRecord {
    private final Patron patron;
    private final Book book;
    private final LocalDate checkoutDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public LendingRecord(Patron patron, Book book, LocalDate checkoutDate) {
        this.patron = Objects.requireNonNull(patron);
        this.book = Objects.requireNonNull(book);
        this.checkoutDate = Objects.requireNonNull(checkoutDate);
        this.dueDate = checkoutDate.plusDays(14);
    }

    public Patron getPatron() {
        return patron;
    }

    public Book getBook() {
        return book;
    }

    public LocalDate getCheckoutDate() {
        return checkoutDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public boolean isActive() {
        return returnDate == null;
    }

    public void markReturned(LocalDate date) {
        if (returnDate != null) {
            throw new IllegalStateException("This record is already returned");
        }
        returnDate = Objects.requireNonNull(date);
    }

    @Override
    public String toString() {
        return book.getTitle()
                + " borrowed by "
                + patron.getName()
                + " on "
                + checkoutDate
                + ", due "
                + dueDate
                + (returnDate == null ? ", not returned" : ", returned " + returnDate);
    }
}
