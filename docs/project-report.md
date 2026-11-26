# Library Management System

### A desktop application built with Java Swing

**Project report submitted in partial fulfilment of the requirements of the course**

| | |
|---|---|
| **Submitted by** | Anshika Meher |
| **Roll number** | ______________________ |
| **Programme / Semester** | ______________________ |
| **Department** | ______________________ |
| **Guide** | ______________________ |
| **Academic year** | 2026–27 |
| **Source code** | https://github.com/Anshika18Meher/library-management-system |

---

## Abstract

The Library Management System is a desktop application written in Java that lets a librarian manage
members, book inventory and loans from a single window. It replaces the paper registers and spreadsheets
used in small libraries with a program that records which member holds which copy, calculates the late fee
automatically when a book comes back, and keeps every record on disk so nothing is lost when the
application is closed.

The application is built on Java Swing for the user interface, on plain object-oriented classes for the
domain model (`Member`, `Book`, `Transaction`), on `java.time` for all date and fine calculations, and on
`java.nio.file` for storage. It is organised in three layers — model, data access and graphical user
interface — so that the rules about lending live in the model rather than in button handlers.

The finished program provides a dashboard with live statistics, separate tabs for members, books,
issue/return and transaction history, validation and safety rules that prevent inconsistent data, and a
human-readable text file as its database. The project demonstrates object-oriented design, event-driven
programming, date arithmetic and file handling in one complete application, and is published with its
full source history, screenshots and documentation on GitHub.

---

## Table of contents

1. Introduction
2. Technology used
3. System analysis
4. System design
5. Implementation
6. Testing
7. Results and discussion
8. Limitations and future scope
9. Conclusion
10. References
- Appendix A — How to run the project
- Appendix B — Viva questions and answers

---

## 1. Introduction

### 1.1 Background

Every library, however small, has to answer the same questions many times a day: which books does the
library own, how many copies of each are on the shelf, who has borrowed what, when is each book due back,
and how much is owed by a member who returns a book late. In a school or neighbourhood library these
questions are usually answered from a register: an entry is written when a book is issued, another when it
is returned, and the fine is worked out by counting days on a calendar.

That method works until the register is large. Then the same book is issued twice because nobody noticed
it was already out, a member's row is misread as another member with a similar name, and the fine is
calculated differently by different people. Software removes these problems by keeping a single set of
records and applying one rule to all of them.

### 1.2 Problem statement

Build a fully functional desktop application for a local business — a library — that:

- maintains the list of members and the book inventory;
- issues and returns books, tracking the due date of every loan;
- calculates the late fee automatically from the dates, using `java.time`;
- stores all data locally so it survives closing the application;
- presents everything through a clean graphical interface rather than a command-line tool.

### 1.3 Objectives

1. Design an object-oriented model in which a loan links one member to one book.
2. Implement the lending rules — loan period, due date, late fee — in the model classes, independent of
   the user interface.
3. Provide a Swing interface with a dashboard, data-entry forms, tables and confirmation dialogs.
4. Persist all records to a local file and restore them on the next launch, safely.
5. Validate input and protect the data from the mistakes a user can make (deleting a member who still
   holds a book, adding the same ISBN twice, issuing a book that is not available).
6. Publish the work on GitHub with documentation so that it can be run and reviewed by anyone.

### 1.4 Scope

The application is intended for a single librarian working at one computer. It covers members, books,
loans, returns, fines displayed and recorded against a loan, and reporting on overdue items.

It deliberately does **not** cover: user accounts and login, multi-user or networked access, payment
collection, reservations, or a web interface. These are listed in Chapter 8 as future work. The
application is written against the JDK and needs no external libraries.

---

## 2. Technology used

### 2.1 Java and Swing

Java was chosen because it is the language of the course, it ships with a mature standard library, and a
desktop program written in it runs unchanged on Windows, Linux and macOS. Swing (`javax.swing`) is part of
the JDK: it provides the window (`JFrame`), tabs (`JTabbedPane`), tables (`JTable`), combo boxes, spinners,
dialogs and layout managers used throughout the application, so the project has no third-party
dependencies at all.

The interface uses the **Nimbus** look-and-feel, which ships with the JDK and looks considerably more
modern than the default Metal theme while still being available on every installation. The look-and-feel
is installed before the window is created.

### 2.2 java.time

All dates are `java.time.LocalDate`. A loan period is a number of calendar days, so a date without a time
or a zone is exactly the right type; `LocalDate` also makes the arithmetic readable
(`issueDate.plusDays(14)`) and correct across month and year boundaries. `ChronoUnit.DAYS.between()`
supplies the number of late days, and `LocalDate.parse` / `toString()` give the ISO format (`2026-11-26`)
used in the data file.

### 2.3 java.nio.file

`java.nio.file.Files` reads and writes the data file with explicit UTF-8 encoding. Files are written to a
temporary file and then moved into place atomically, so a crash in the middle of a save cannot leave a
half-written database.

### 2.4 Maven, Git and GitHub

The project uses the standard Maven directory layout (`src/main/java`) and includes a `pom.xml`, so it
opens directly in IntelliJ IDEA, Eclipse or VS Code; Maven itself is optional because the program can be
compiled with `javac`. Git records the development history and GitHub hosts the published repository, from
where the project can be cloned and run with a single command.

### 2.5 Why a desktop application

The brief asks for a desktop application, and a desktop program suits the setting: a library issue desk
has one computer, does not depend on a network, and needs the data to remain on that machine. A Swing
application also demonstrates event handling and layout management, which a console program cannot.

---

## 3. System analysis

### 3.1 The existing system

The manual system is a register plus a stack of member cards. Its weaknesses are:

- **Duplicate issue.** Two people can be given the same copy because the register is only read by eye.
- **Lost history.** A torn page loses a member's borrowing record permanently.
- **Inconsistent fines.** The fee depends on who counts the days, and on when the return is written down.
- **No overview.** Nobody can answer "how many books are overdue today" without reading every row.

### 3.2 The proposed system

A single-window desktop application with five tabs. Every action updates the in-memory lists, the tables
and the dashboard, and is written to the data file immediately, so the screen and the disk never disagree
for long. The rules that a librarian applies by hand become checks in the program.

### 3.3 Functional requirements

| ID | Requirement |
|----|-------------|
| FR1 | Add a member with name, email, phone and an automatically recorded join date. |
| FR2 | Remove a member, but not while the member holds a book. |
| FR3 | Add a book with title, author, ISBN and number of copies; update the number of copies of an existing ISBN. |
| FR4 | Remove a book, but not while a copy is on loan. |
| FR5 | Issue an available copy to a member; record the issue date and a due date 14 days later. |
| FR6 | Refuse to issue a book that is unavailable, that the member already holds, or when the member already has three books. |
| FR7 | Return a book, record the return date and restore the copy to the shelf. |
| FR8 | Calculate the late fee at 5.00 per day after the due date and show it at the moment of return. |
| FR9 | Show all transactions with their dates, fine and status, and list the loans that are overdue. |
| FR10 | Show live totals: members, titles, books on loan, overdue loans and outstanding fines. |
| FR11 | Save all data locally and restore it at the next launch. |

### 3.4 Non-functional requirements

- **Usability** — a librarian can complete issue and return in three clicks; warnings explain what is
  wrong instead of failing silently.
- **Reliability** — a save never leaves a corrupt file; a damaged line is skipped and reported rather
  than crashing the program; the original file is copied before anything is overwritten.
- **Maintainability** — the three layers are separate packages; the lending rules live in the model and
  can be read without reading any Swing code.
- **Portability** — pure JDK, no external libraries; runs on any machine with Java 17 or later.
- **Performance** — with a few thousand records every operation is instantaneous; lists are linear and
  the dataset is small.

### 3.5 Feasibility

*Technical:* only the JDK is required, and Swing and `java.time` are parts of it. *Economic:* no licences,
no servers, no database installation. *Operational:* the interface follows the paper register's own
categories — members, books, loans — so staff need no training beyond reading the tabs.

### 3.6 Hardware and software requirements

| | Minimum |
|---|---|
| Processor | Any x86-64 or ARM processor |
| Memory | 512 MB free |
| Disk | 20 MB for the JDK, under 1 MB for the application and its data |
| Operating system | Windows 10/11, Linux or macOS |
| Software | JDK 17 or later (developed and tested on JDK 21) |

---

## 4. System design

### 4.1 Architecture

The application is divided into three layers, each in its own package:

```
com.library
├── Main.java              entry point: installs the look-and-feel, opens the window
├── model/                 domain classes and rules (no Swing, no file access)
│   ├── Member.java
│   ├── Book.java
│   └── Transaction.java
├── data/
│   └── DataStore.java     reads and writes the whole dataset
└── gui/
    └── MainFrame.java     dashboard, tabs, tables, forms, dialogs
```

The dependency direction is always downwards: the GUI uses the model and the data layer, the data layer
uses the model, and the model uses neither. A rule such as "a copy cannot be issued when none is
available" therefore exists once, in `Book`, and is enforced no matter which screen calls it.

### 4.2 Class diagram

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
        +syncAvailable(int openLoans)
    }

    class Transaction {
        -String transactionId
        -String memberId
        -String bookId
        -LocalDate issueDate
        -LocalDate dueDate
        -LocalDate returnDate
        +daysOverdue(LocalDate asOf) long
        +calculateFine(LocalDate asOf) double
        +isCurrentlyOverdue(LocalDate today) boolean
        +markReturned(LocalDate date)
    }

    class DataStore {
        +save(path, members, books, transactions)
        +load(path) LoadedData
        +backup(path)
    }

    class MainFrame {
        -List~Member~ members
        -List~Book~ books
        -List~Transaction~ transactions
        +refreshAll()
    }

    Member "1" --> "0..*" Transaction : memberId
    Book "1" --> "0..*" Transaction : bookId
    MainFrame --> Member
    MainFrame --> Book
    MainFrame --> Transaction
    MainFrame --> DataStore
```

A `Transaction` stores the **IDs** of its member and book rather than the objects themselves. That is what
makes the system relational in the sense the brief asks for: the three lists are independent, a loan is a
link between them, and the same member or book appears in many loans.

### 4.3 Data model and file format

| Record | Fields |
|---|---|
| Member | `memberId`, `name`, `email`, `phone`, `joinDate` |
| Book | `bookId`, `title`, `author`, `isbn`, `totalCopies`, `availableCopies` |
| Transaction | `transactionId`, `memberId`, `bookId`, `issueDate`, `dueDate`, `returnDate` |

The records are stored in `library_data.txt`, one record per line, with fields separated by `|`:

```
MEMBER|M001|Anshika Meher|anshika@example.com|9876543210|2026-06-01
BOOK|B001|Clean Code|Robert C. Martin|9780132350884|4|3
TRANSACTION|T001|M001|B001|2026-11-01|2026-11-15|-
```

A `-` in the return field means the book is still out. Any `|` typed by a user is replaced by a space
before saving, so the separator can never occur inside a value. The format was chosen over JSON or SQLite
because it can be read and corrected in a text editor, needs no library, and makes the structure of the
data visible in the report.

### 4.4 Module description

| Module | Responsibility |
|---|---|
| `Main` | Installs the Nimbus look-and-feel and creates the main window on the event dispatch thread. |
| `MainFrame` | Builds the five tabs, handles every button, keeps the in-memory lists, refreshes the display. |
| `Member` | Plain record of a borrower; immutable identity, editable contact details. |
| `Book` | Inventory record; owns the copy counts and the rules that guard them. |
| `Transaction` | One loan; owns the due date, the overdue arithmetic and the fine. |
| `DataStore` | Serialises and parses the whole dataset; guarantees an atomic save and a backup. |

### 4.5 Use cases

| Actor | Use case | Result |
|---|---|---|
| Librarian | Add member / book | Record created, table and dashboard updated, file saved |
| Librarian | Remove member / book | Allowed only when no loan is open; asks for confirmation |
| Librarian | Issue book | Transaction created, due date set, copy count reduced |
| Librarian | Return book | Return date recorded, fine shown, copy count restored |
| Librarian | Review dashboard | Totals and the list of overdue loans |
| Librarian | Review transactions | Full history with status Issued / Overdue / Returned |

---

## 5. Implementation

### 5.1 Model classes

`Member` and `Book` are small data classes with `final` identity fields and setters only for the values
that may change. `Book` owns the invariants of the inventory:

```java
public void decrementAvailable() {
    if (availableCopies <= 0) {
        throw new IllegalStateException("No copies of '" + title + "' are available to issue.");
    }
    availableCopies--;
}
```

Because the method throws instead of quietly doing nothing, a mistake elsewhere in the program surfaces
immediately instead of turning into a record that says a copy was issued when it was not. The constructor
validates the counts in the same spirit: a file line claiming more available copies than total copies is
rejected, and counted as a damaged line.

### 5.2 The loan and the late fee

Everything about the due date and the fine lives in `Transaction`:

```java
public static final int LOAN_PERIOD_DAYS = 14;
public static final double FINE_PER_DAY = 5.0;

public Transaction(String id, String memberId, String bookId, LocalDate issueDate) {
    ...
    this.dueDate = issueDate.plusDays(LOAN_PERIOD_DAYS);
}

public long daysOverdue(LocalDate asOf) {
    LocalDate compareDate = (returnDate != null) ? returnDate : asOf;
    return Math.max(ChronoUnit.DAYS.between(dueDate, compareDate), 0);
}

public double calculateFine(LocalDate asOf) {
    return daysOverdue(asOf) * FINE_PER_DAY;
}
```

Two properties follow directly from this design and are worth stating in the viva:

- the fine is **zero on the due date** and starts at 5.00 the next day, because the difference between the
  due date and the return date is zero on the due date itself;
- the fine **stops growing** at the moment of return, because a returned loan is always evaluated against
  its own return date, whatever "today" is when the record is displayed.

`markReturned()` refuses a second return and a return date earlier than the issue date.

### 5.3 Persistence

`DataStore.save()` writes every record to a temporary file and then moves it over the original:

```java
Path temp = Paths.get(filePath + ".tmp");
Files.write(temp, text.getBytes(StandardCharsets.UTF_8),
        StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
try {
    Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
} catch (AtomicMoveNotSupportedException ex) {
    Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
}
```

A reader therefore always sees either the previous complete file or the new complete file, never a
truncated one. On load, each line is parsed with an explicit field count and typed exceptions; a bad line
is skipped, described ("line 7: expected 6 fields, found 5") and reported in a dialog, and the file is
copied to `library_data.txt.bak` before anything is written, so a hand-edited file is never silently
destroyed.

After loading, the program does not trust the stored copy counts: for every book it recomputes
`available = total − open loans`. A file that disagrees with its own loans is corrected on the screen, and
the two can never drift apart. The ID counters are also derived from the records **and** the loans, so a
deleted ID — say `M005` — is never handed out again to a different person.

### 5.4 The interface

The window has five tabs: **Dashboard**, **Members**, **Books**, **Issue / Return** and **Transactions**. A
`JTabbedPane` holds the panels, a `JTable` with a non-editable `DefaultTableModel` shows each list, and
every action ends in the same `refreshAll()` call, which rebuilds all tables, the dashboard labels and the
combo boxes from the in-memory lists. There is exactly one source of truth, so a new loan immediately
appears in the transactions table, in the dashboard totals and in the "Open Loan" selector.

Two details improve the experience: the return list shows a loan as *"Clean Code — Anshika Meher (due
2026-11-15)"* through a cell renderer instead of the raw IDs, and a label under it states the fine that
would be charged if the book came back today.

---

## 6. Testing

### 6.1 Strategy

Testing was done at two levels. The rules that do not need a screen — dates, fines, copy counts, the file
format — were exercised by a small verification program that calls the model and data classes directly
with fixed dates, so the results do not change with the calendar. The screens were then tested by hand in
the running application, following the same cases a librarian would hit in a demonstration.

### 6.2 Automated checks

Fifteen checks were run against the compiled classes; all fifteen passed.

| # | Check | Expected | Result |
|---|---|---|---|
| 1 | Due date of a loan issued 2026-11-01 | 2026-11-15 | Pass |
| 2 | Fine on the due date | 0.00 | Pass (0.0) |
| 3 | Fine three days late | 15.00 | Pass |
| 4 | Fine eleven days late | 55.00 | Pass |
| 5 | Fine when returned early | 0.00 | Pass |
| 6 | Fine of a returned loan, recalculated later | frozen at the return date (15.00) | Pass |
| 7 | Returning the same loan twice | refused | Pass (`IllegalStateException`) |
| 8 | Return date before the issue date | refused | Pass (`IllegalArgumentException`) |
| 9 | Issue when no copy is available | refused, count stays 0 | Pass |
| 10 | Adding a negative number of copies | refused | Pass |
| 11 | A book with more available than total copies | refused | Pass |
| 12 | Availability recomputed from open loans | total 2, open 1 → available 1 | Pass |
| 13 | Save and reload a member, a book and a loan | all three restored with their dates and counts | Pass |
| 14 | File containing two damaged lines and one good line | two skipped and described, good line loaded | Pass |
| 15 | Backup of the data file | `.bak` copy created | Pass |

### 6.3 Manual tests in the running application

| # | Action | Expected | Observed |
|---|---|---|---|
| 1 | Add a member with an empty name | warning, nothing added | "Name is required." |
| 2 | Add a member with valid details | new row `M004` with today's join date | as expected |
| 3 | Close and reopen the application | the new member still present | total members 4 after restart |
| 4 | Remove a member who holds a book | refused with an explanation | "…still has books on loan. Return them before removing the member." |
| 5 | Remove a row without selecting one | warning | "Select a member to remove." / "Select a book to remove." |
| 6 | Add a book whose ISBN already exists | offer to add copies to the existing title | accepted: total 4 → 5, available 3 → 4 |
| 7 | Issue a book the member already holds | refused | "Anshika Meher already has a copy of \"Clean Code\" on loan." |
| 8 | Issue an available book | loan created, due date 14 days later | issued 2026-11-26, due 2026-12-10 |
| 9 | Return a book on the day it was issued | no fine, copy restored | "Returned on time. No fine." |
| 10 | Open the dashboard with one overdue loan | 1 overdue item, outstanding fine 55.00 | as expected |
| 11 | Select an overdue loan on the return tab | fine shown before returning | "Late by 11 day(s) — fine so far: 55.00" |

---

## 7. Results and discussion

### 7.1 Dashboard

![Dashboard](https://raw.githubusercontent.com/Anshika18Meher/library-management-system/main/screenshots/01-dashboard.png)

The dashboard answers the librarian's first question of the day — how many members, how many titles, how
many books are out, what is overdue and how much is owed — without opening a single record, and lists the
overdue loans with their days late and current fine.

### 7.2 Members and books

![Members](https://raw.githubusercontent.com/Anshika18Meher/library-management-system/main/screenshots/02-members.png)

![Books](https://raw.githubusercontent.com/Anshika18Meher/library-management-system/main/screenshots/03-books.png)

Both tabs follow the same pattern: the list above, the entry form below. The books table shows total and
available copies side by side, so the effect of every issue and return is visible immediately.

### 7.3 Issue and return

![Issue and return](https://raw.githubusercontent.com/Anshika18Meher/library-management-system/main/screenshots/04-issue-return.png)

The issue panel offers only the books that are actually available; the return panel lists only open loans
and states the fine before the book is taken back, so the librarian can tell the member the amount at the
desk rather than afterwards.

### 7.4 Transactions

![Transactions](https://raw.githubusercontent.com/Anshika18Meher/library-management-system/main/screenshots/05-transactions.png)

The history keeps every loan with its issue, due and return dates, the fine it incurred and a status
derived from the dates: Issued, Overdue or Returned.

### 7.5 Discussion

The project meets every point of the brief: a functional Swing desktop application, an object-oriented
model with `Member`, `Book` and `Transaction`, a dashboard for members and inventory, late fees computed
from timestamps with `java.time`, and persistence to a local file. Building it made the value of the
layering obvious: the same `Transaction` class produced the fine on the return tab, the overdue table and
the dashboard total, because the calculation exists in one place only.

The most instructive part was the review pass. A first version "worked", but a careful review found that a
failed load could wipe the data file, that deleting a member left loans pointing at nothing, and that a
deleted ID could be reissued to a new person. Each of these is a design error rather than a typing mistake,
and each was fixed at the level where it belongs — the file writer, the delete guards, the ID counters —
which is the kind of reasoning the exercise was meant to teach.

---

## 8. Limitations and future scope

**Limitations**

- Single user on a single computer; there is no login, so anyone at the machine can edit the records.
- Fines are calculated and recorded per loan, but payment is not tracked, so "Outstanding fines" shows
  fines still accruing on overdue loans rather than an amount owed after return.
- A member's contact details cannot be edited in the interface yet (the model supports it).
- No search or sort on the tables; with a very large library the lists would become inconvenient.

**Future scope**

1. **SQLite through JDBC.** The brief allows a lightweight database; only `DataStore` would change, which
   is the practical demonstration of why the layers were separated.
2. **Fine payment tracking** — a `paid` flag on the loan and a small payments report.
3. **Search and sorting** on every table, with `TableRowSorter` and a filter box.
4. **Edit member and book** so that the CRUD set is complete.
5. **Reservations and a waiting list** for titles that are fully issued.
6. **Login for the librarian**, and a read-only mode for a member to see their own loans.
7. **JUnit tests** for the model, turned into a Maven build that runs them on every push.

---

## 9. Conclusion

The Library Management System shows that a small, well-structured Java application can replace a paper
register completely. The domain is modelled as three classes and one link between them; the lending rules
— the fourteen-day period, the five-per-day fine, the availability of a copy — are expressed once, in the
model, and reused by every screen; the interface is a thin layer that displays those rules and collects
input; and the data survives restarts through a plain text file that is written safely and read
defensively.

The project satisfies the objectives set out in Chapter 1 and covers every requirement of the assignment
brief. It is published on GitHub with its source history, screenshots, a class diagram and instructions to
run it, so the work can be reviewed, reproduced and extended.

---

## 10. References

1. Oracle. *The Java Tutorials — Creating a GUI With Swing.*
   https://docs.oracle.com/javase/tutorial/uiswing/
2. Oracle. *Java Platform, Standard Edition 21 API Specification — `java.time`, `java.nio.file`.*
   https://docs.oracle.com/en/java/javase/21/docs/api/
3. Oracle. *Java Tutorials — Date Time.* https://docs.oracle.com/javase/tutorial/datetime/
4. Apache Maven Project. *Introduction to the Standard Directory Layout.*
   https://maven.apache.org/guides/introduction/introduction-to-the-standard-directory-layout.html
5. GitHub Docs. *About READMEs* and *.gitignore.* https://docs.github.com/
6. Gamma, E., Helm, R., Johnson, R., Vlissides, J. *Design Patterns: Elements of Reusable
   Object-Oriented Software.* Addison-Wesley, 1994. (Model–view separation and the layered structure used
   here.)
7. Project repository: https://github.com/Anshika18Meher/library-management-system

---

## Appendix A — How to run the project

```bash
git clone https://github.com/Anshika18Meher/library-management-system.git
cd library-management-system
./run.sh          # macOS / Linux — compiles, copies the demo data, starts the app
run.bat           # Windows
```

The demo dataset in `sample-data/library_data.txt` contains three members, five titles and three loans,
one of them overdue. The same project opens directly in IntelliJ IDEA (the `pom.xml` is detected) and the
application starts from `com.library.Main`.

---

## Appendix B — Viva questions and answers

**1. Why are `Member`, `Book` and `Transaction` separate classes?**
Each is a different entity with different responsibilities: a member holds borrower details, a book holds
inventory counts, and a transaction records one loan and owns its dates and fine. Separating them keeps
each class small and lets the same member or book appear in many loans.

**2. Where is encapsulation used?**
`Book` keeps its copy counts private and exposes `isAvailable()`, `decrementAvailable()` and
`incrementAvailable()`. No other class can set a count directly, so the invariant "0 ≤ available ≤ total"
holds everywhere.

**3. Where do inheritance and overriding appear?**
`MainFrame extends JFrame`, so it inherits window behaviour from Swing and only adds the application's
tabs and handlers. The model classes override `toString()` to give readable labels.

**4. How does a transaction link a member and a book?**
It stores `memberId` and `bookId` — the keys — instead of embedding the objects. The window resolves those
IDs to names and titles when it displays the table, which is the same idea as a foreign key in a database.

**5. Why `LocalDate` rather than `Date` or a timestamp?**
The rules count calendar days, so a date without time or zone is the correct type. `LocalDate` is
immutable and its arithmetic (`plusDays`) is unambiguous, whereas the older `Date` mixes date and time and
is mutable.

**6. How is the due date set?**
In the `Transaction` constructor: `dueDate = issueDate.plusDays(14)`. The loan period is a named constant
in the same class, so changing the library's policy changes one line.

**7. How is the fine calculated, and what happens exactly on the due date?**
`ChronoUnit.DAYS.between(dueDate, returnDate)` — or between the due date and today while the book is out —
and the result is multiplied by 5.00, with negatives treated as zero. On the due date the difference is
zero, so the fine is zero; one day later it is 5.00.

**8. What does the dashboard's "Outstanding fines" figure include?**
The current fines of loans that are past due and not yet returned. A returned loan's fine is fixed on the
transaction and no longer accrues, so it is excluded from that figure.

**9. How is the data stored, and what happens if the file is damaged or the program crashes while saving?**
One line per record with `|` as the separator. Saves go to a temporary file that is moved over the
original in one atomic step, so the file is never half-written. Each line is validated on load; a bad line
is skipped and reported, and the original file is copied to `.bak` before the program writes anything.

**10. Why does deleting a member require the member to have no open loans, and what would happen
otherwise?**
Otherwise the loan would keep a member ID that no longer exists: the transactions table would show the raw
ID instead of a name, and a copy would stay marked as issued with nobody to return it. The guard keeps the
three record types consistent.
