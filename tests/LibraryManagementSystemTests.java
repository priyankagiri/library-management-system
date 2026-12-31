import exception.LibraryException;
import model.Book;
import model.Patron;
import designpattern.AuthorSearchStrategy;
import designpattern.IsbnSearchStrategy;
import designpattern.TitleSearchStrategy;
import service.LibraryService;

public class LibraryManagementSystemTests {
    public static void main(String[] args) throws LibraryException {
        testCheckoutReturnAndHistory();
        testUnavailableBook();
        testSearchStrategies();
        testReservationNotification();
        testCannotRemoveBorrowedBook();
        System.out.println("All tests passed.");
    }

    private static void testCheckoutReturnAndHistory() throws LibraryException {
        LibraryService library = createLibrary();
        library.checkout("P1", "ISBN1");
        assertEquals(0, library.requireBook("ISBN1").getAvailableCopies());
        library.returnBook("P1", "ISBN1");
        assertEquals(1, library.requireBook("ISBN1").getAvailableCopies());
        assertEquals(1, library.requirePatron("P1").getBorrowingHistory().size());
    }

    private static void testUnavailableBook() throws LibraryException {
        LibraryService library = createLibrary();
        library.checkout("P1", "ISBN1");
        try {
            library.checkout("P2", "ISBN1");
            throw new AssertionError("Expected unavailable book exception");
        } catch (LibraryException expected) {
            assertEquals("No copies are available", expected.getMessage());
        }
    }

    private static void testSearchStrategies() throws LibraryException {
        LibraryService library = createLibrary();
        assertEquals(1, library.search(new TitleSearchStrategy(), "Clean").size());
        assertEquals(1, library.search(new AuthorSearchStrategy(), "Martin").size());
        assertEquals(1, library.search(new IsbnSearchStrategy(), "ISBN1").size());
    }

    private static void testReservationNotification() throws LibraryException {
        LibraryService library = createLibrary();
        library.checkout("P1", "ISBN1");
        library.reserveBook("P2", "ISBN1");
        library.returnBook("P1", "ISBN1");
        assertEquals(1, library.requirePatron("P2").getNotifications().size());
    }

    private static void testCannotRemoveBorrowedBook() throws LibraryException {
        LibraryService library = createLibrary();
        library.checkout("P1", "ISBN1");
        try {
            library.removeBook("ISBN1");
            throw new AssertionError("Expected borrowed book removal exception");
        } catch (LibraryException expected) {
            assertEquals("A borrowed copy cannot be removed", expected.getMessage());
        }
    }

    private static LibraryService createLibrary() throws LibraryException {
        LibraryService library = new LibraryService();
        library.addBook(new Book("Clean Code", "Robert Martin", "ISBN1", 2008, 1));
        library.registerPatron(new Patron("P1", "Asha", "asha@example.com"));
        library.registerPatron(new Patron("P2", "Daniel", "daniel@example.com"));
        return library;
    }

    private static void assertEquals(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("Expected " + expected + " but got " + actual);
        }
    }
}
