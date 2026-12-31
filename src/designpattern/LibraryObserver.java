package designpattern;

public interface LibraryObserver {
    void onBookAvailable(String isbn, String title);
}
