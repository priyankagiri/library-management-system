import java.time.LocalDate;

import exception.LibraryException;
import model.Book;
import model.LendingRecord;
import model.Patron;
import designpattern.AuthorSearchStrategy;
import designpattern.IsbnSearchStrategy;
import designpattern.TitleSearchStrategy;
import service.LibraryService;

public class Main {
    public static void main(String[] args) throws LibraryException {
        LibraryService library = new LibraryService();

        library.addBook(new Book("A good's guide to murder", "Holly Jackson", "9780132350884", 2008, 2));
        library.addBook(new Book("We are there for each other", "Sagar Chudesara", "9780134685991", 2018, 1));
        library.registerPatron(new Patron("P001", "Asha Rao", "asha@example.com"));
        library.registerPatron(new Patron("P002", "Priyanka S Nair", "priyanka@example.com"));

        LendingRecord loan = library.checkout("P001", "9780132350884", LocalDate.now());

        System.out.println("========>>>> Checked out: " + loan);
        System.out.println("Search by title>>>> " + library.search(new TitleSearchStrategy(), "murder"));
        System.out.println("Search by author>>>> " + library.search(new AuthorSearchStrategy(), "Sagar"));
        System.out.println("Search by ISBN>>>> " + library.search(new IsbnSearchStrategy(), "9780134685991"));

        library.reserveBook("P002", "9780132350884");
        library.reserveBook("P002", "9780134685991");
        library.checkout("P002", "9780134685991");
        library.returnBook("P001", "9780132350884");
        System.out.println("Notifications: " + library.requirePatron("P002").getNotifications());

        System.out.println("Active loans: " + library.getActiveLoans());
        System.out.println("Inventory: " + library.getInventory());
    }
}
