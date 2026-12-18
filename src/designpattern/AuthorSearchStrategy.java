package designpattern;

import java.util.List;

import model.Book;
//Strategy Pattern: different search approaches such as title, author, and ISBN
public class AuthorSearchStrategy implements BookSearchStrategy {
    @Override
    public List<Book> search(List<Book> books, String query) {
        String normalized = query == null ? "" : query.trim().toLowerCase();
        return books.stream()
                .filter(book -> book.getAuthor().toLowerCase().contains(normalized))
                .toList();
    }
}
