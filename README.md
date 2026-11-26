# Library Management System

A desktop Library Management System built with **Java Swing**. It lets a librarian manage members and
book inventory, issue and return books, and calculate late fees automatically — with all data saved to
a local file so nothing is lost when the app is closed.

Built as a college project demonstrating object-oriented design, `java.io` file handling and `java.time`.

![Dashboard](screenshots/01-dashboard.png)

## Features

- **Dashboard** — live counts of members, titles, books on loan, overdue loans and total outstanding fines,
  plus a table of everything currently overdue.
- **Members** — add and remove members with name, email and phone; join date is recorded automatically.
- **Books** — add and remove titles with author, ISBN and number of copies; available copies update as
  books are issued and returned.
- **Issue / Return** — issue an available book to a member (14-day loan), return it with the fee computed
  on the spot.
- **Automatic late fee** — 5.00 per day after the due date, calculated with `java.time` (`ChronoUnit.DAYS`),
  finalised when a book comes back.
- **Transactions** — full history with issue date, due date, return date, fine and status
  (Issued / Returned / Overdue).
- **Persistence** — every change is written to `library_data.txt` on save and on exit, and reloaded at
  startup.
- **Loan rules** — 14-day loan, one copy per title per member, at most 3 books on loan at a time.
- **Data safety** — saves are written to a temporary file and swapped in, so a crash cannot corrupt the
  data file; a damaged file is copied to `library_data.txt.bak` before anything is overwritten; members
  and books with open loans cannot be deleted.

## Screens

| Members | Books |
| --- | --- |
| ![Members](screenshots/02-members.png) | ![Books](screenshots/03-books.png) |

| Issue / Return | Transactions |
| --- | --- |
| ![Issue and return](screenshots/04-issue-return.png) | ![Transactions](screenshots/05-transactions.png) |

## How the assignment brief is covered

| Requirement | Where it is implemented |
| --- | --- |
| Desktop app with Swing | `com.library.gui.MainFrame` — tabbed window, tables, forms, dialogs |
| Classes for `Member`, `Book`, `Transaction` | `com.library.model` |
| Admin adds/removes members, checks inventory | Members and Books tabs, dashboard counters |
| Late fee from timestamps (`java.time`) | `Transaction.daysOverdue()` / `calculateFine()` |
| Persistence to a local file | `com.library.data.DataStore` (pipe-delimited text, UTF-8) |
| Clean GUI | Nimbus look-and-feel, dashboard cards, colour-coded status column |

## Class diagram

The domain model is three plain classes; a `Transaction` links one `Member` to one `Book` by ID, which is
what makes the "relational system" in the brief work.

```mermaid
classDiagram
    class Member {
        -String memberId
        -String name
        -String email
        -String phone
        -LocalDate joinDate
        +getName() String
        +getJoinDate() LocalDate
    }

    class Book {
        -String bookId
        -String title
        -String author
        -String isbn
        -int totalCopies
        -int availableCopies
        +isAvailable() boolean
        +decrementAvailable()
        +incrementAvailable()
        +addCopies(int count)
    }

    class Transaction {
        -String transactionId
        -String memberId
        -String bookId
        -LocalDate issueDate
        -LocalDate dueDate
        -LocalDate returnDate
        +isReturned() boolean
        +markReturned(LocalDate date)
        +daysOverdue(LocalDate asOf) long
        +calculateFine(LocalDate asOf) double
        +isCurrentlyOverdue(LocalDate today) boolean
    }

    class DataStore {
        +load(path) List
        +save(path, members, books, transactions)
    }

    class MainFrame {
        -List~Member~ members
        -List~Book~ books
        -List~Transaction~ transactions
        +refreshAll()
    }

    MainFrame --> Member
    MainFrame --> Book
    MainFrame --> Transaction
    MainFrame --> DataStore
    Transaction "0..*" --> "1" Member : memberId
    Transaction "0..*" --> "1" Book : bookId
```

## Getting started

**Requirements:** JDK 17 or newer (developed and tested on JDK 21).

### Option 1 — terminal (no build tool)

```bash
git clone https://github.com/<your-username>/library-management-system.git
cd library-management-system
./run.sh          # macOS / Linux
run.bat           # Windows
```

`run.sh` copies the demo data on first run, compiles everything into `out/` and launches the app.

### Option 2 — any IDE (IntelliJ IDEA, Eclipse, VS Code)

Open the folder as a project and run `com.library.Main`. With IntelliJ, the included `pom.xml` is detected
automatically; other IDEs just need `src/main/java` on the source path.

### Option 3 — Maven

```bash
mvn compile
mvn exec:java
```

### Demo data

`sample-data/library_data.txt` contains three members, five titles and three loans (one overdue, one
returned late, one on time). Copy it to the project root as `library_data.txt` to open the app with
that data — `run.sh` does this for you on a fresh checkout.

## Project structure

```
.
├── pom.xml                          Maven build (optional)
├── run.sh / run.bat                 one-step build + run scripts
├── sample-data/
│   └── library_data.txt             demo dataset
├── screenshots/                     README images
└── src/main/java/com/library/
    ├── Main.java                    entry point; installs the look-and-feel
    ├── model/
    │   ├── Book.java                inventory item, copy counts
    │   ├── Member.java              library member
    │   └── Transaction.java         loan record; due date + late-fee logic
    ├── data/
    │   └── DataStore.java           save / load the whole dataset
    └── gui/
        └── MainFrame.java           dashboard, tabs, tables, dialogs
```

## Project report

The full written report — abstract, requirements, design, implementation, test results, screenshots,
conclusion and viva questions — is in [`docs/project-report.md`](docs/project-report.md).

## Data format

One record per line, fields separated by `|`. Literal `|` characters typed by the user are replaced with
a space before saving, so the format can never become ambiguous.

```
MEMBER|M001|Anshika Meher|anshika@example.com|9876543210|2026-06-01
BOOK|B001|Clean Code|Robert C. Martin|9780132350884|4|3
TRANSACTION|T001|M001|B001|2026-11-01|2026-11-15|-
```

- `MEMBER|id|name|email|phone|joinDate`
- `BOOK|id|title|author|isbn|totalCopies|availableCopies`
- `TRANSACTION|id|memberId|bookId|issueDate|dueDate|returnDate` (`-` while the book is still out)

Malformed lines are skipped on load instead of crashing the app, and IDs restart past the highest number
already stored.

## Design notes

- **Layered packages** — `model` holds plain data classes and business rules, `data` handles persistence,
  `gui` handles presentation. The GUI never parses the file itself.
- **Business rules live in the model** — impossible operations throw instead of failing silently:
  `Book.decrementAvailable()` refuses to go below zero, `Book` rejects impossible copy counts, and
  `Transaction.markReturned()` rejects a second return or a return before the issue date.
  `calculateFine()` uses the real return date once a book is back, or "today" while it is out.
- **Single source of truth** — every table is rebuilt from the in-memory lists through `refreshAll()`, so
  the dashboard, tables and combo boxes can never disagree. On load, available copies are recomputed as
  *total minus open loans*, so the file can never report stock that the loans contradict.
- **Swing threading** — the window is created on the Event Dispatch Thread (`SwingUtilities.invokeLater`).

## Possible next steps

- Swap the text file for **SQLite via JDBC** — the assignment allows it, and `DataStore` is the only class
  that would change.
- Search / filter boxes on the Members and Books tables.
- A login screen for the librarian role.
- Export the transactions table to CSV.
- JUnit tests for `Transaction.calculateFine()` and the `Book` copy-count rules.

## License

MIT — see [LICENSE](LICENSE).
