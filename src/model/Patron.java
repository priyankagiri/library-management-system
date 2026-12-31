package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import designpattern.LibraryObserver;

public class Patron implements LibraryObserver {
    private String patronId;
    private String name;
    private String email;
    private final List<LendingRecord> borrowingHistory = new ArrayList<>();
    private final List<String> notifications = new ArrayList<>();

    public Patron(String patronId, String name, String email) {
        if (patronId == null || patronId.isBlank()) {
            throw new IllegalArgumentException("Patron ID is required");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Patron name is required");
        }
        this.patronId = patronId.trim();
        this.name = name.trim();
        this.email = email == null ? "" : email.trim();
    }

    public String getPatronId() {
        return patronId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public List<LendingRecord> getBorrowingHistory() {
        return List.copyOf(borrowingHistory);
    }

    public List<String> getNotifications() {
        return List.copyOf(notifications);
    }

    public void update(String name, String email) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Patron name is required");
        }
        this.name = name.trim();
        this.email = email == null ? "" : email.trim();
    }

    public void addBorrowingRecord(LendingRecord record) {
        borrowingHistory.add(record);
    }

    @Override
    public void onBookAvailable(String isbn, String title) {
        notifications.add("The reserved book is now available: " + title + " (ISBN " + isbn + ")");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Patron patron)) return false;
        return patronId.equals(patron.patronId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(patronId);
    }

    @Override
    public String toString() {
        return name + " (" + patronId + ", " + email + ")";
    }
}
