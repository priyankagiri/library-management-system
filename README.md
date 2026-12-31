# Library Management System

A Java console application that demonstrates Object-Oriented Programming, SOLID principles, collections, logging, Strategy, and Observer patterns.

The assignment explicitly excludes databases and external APIs. This implementation keeps all data in memory.

## Features

- Add, update, and remove books
- Search by title, author, or ISBN
- Register and update patrons
- Track patron borrowing history
- Checkout and return books
- Track available copies
- Reserve unavailable books and notify the next patron

## Project Structure

```text
src/
  exception/   Custom application exceptions
  model/       Book, Patron, and LendingRecord classes
  designpattern/ Search Strategy and Observer interfaces/implementations
  service/     Library operations and business rules
  Main.java    Console demonstration
tests/         Plain Java assertion tests
```

## Requirements

- Java 17 or newer
- Windows batch scripts are included


## Design Decisions

- Each ISBN represents one inventory item and may have multiple copies.
- The loan period is 14 days.
- A patron cannot borrow the same ISBN twice while it is already active.
- A borrowed copy cannot be removed from inventory.
- Reservations are processed in first-in, first-out order.
- Availability is notified through the Observer interface.

## Design Patterns

- **Strategy:** title, author, and ISBN searches.
- **Observer:** patron availability notifications for reservations.
