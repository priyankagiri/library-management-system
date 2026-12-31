package model;

import java.util.Objects;

public class Book {
    private String title;
    private String author;
    private String isbn;
    private int publicationYear;
    private int availableCopies;

    public Book(String title, String author, String isbn, int publicationYear, int availableCopies) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title is required");
        }
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author is required");
        }
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("ISBN is required");
        }
        if (publicationYear < 0) {
            throw new IllegalArgumentException("Publication year cannot be negative");
        }
        if (availableCopies < 0) {
            throw new IllegalArgumentException("Available copies cannot be negative");
        }

        this.title = title.trim();
        this.author = author.trim();
        this.isbn = isbn.trim();
        this.publicationYear = publicationYear;
        this.availableCopies = availableCopies;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void update(String title, String author, int publicationYear) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title is required");
        }
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author is required");
        }
        if (publicationYear < 0) {
            throw new IllegalArgumentException("Publication year cannot be negative");
        }
        this.title = title.trim();
        this.author = author.trim();
        this.publicationYear = publicationYear;
    }

    public void incrementCopies() {
        availableCopies++;
    }

    public void decrementCopies() {
        if (availableCopies == 0) {
            throw new IllegalStateException("No copies are available");
        }
        availableCopies--;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Book book)) return false;
        return isbn.equals(book.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isbn);
    }

    @Override
    public String toString() {
        return title + " by " + author + " (ISBN: " + isbn +
                ", " + publicationYear + ", copies available: " + availableCopies + ")";
    }
}
