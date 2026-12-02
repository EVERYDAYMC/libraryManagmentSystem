# Library Management System

A Java console application for a small library. It is meant to let staff manage books and members, and let members borrow and return books. The project is still in progress and is not finished.

## Current status

The domain layer is in place: books, users, loans, file storage, and services. The console menu in `src/Main.java` is only a sketch. It calls `LibraryService` and `LibraryServiceImpl`, and those classes are not in the repository, so the program does not run yet.

## What is implemented

Books

- Add, list, search, update, and delete books
- Each book has an ISBN, title, author, category, total copies, and available copies
- Search matches ISBN, title, author, or category
- A book with an active loan cannot be deleted

Members

- Register a user with username, full name, email, phone, and role (`ADMIN` or `USER`)
- Update a profile, reset a password, block or unblock a user, and delete a user
- Passwords are stored as a PBKDF2-HMAC-SHA256 hash
- Login and password change exist in `AuthService`

Loans

- Borrow a book for 14 days
- A user can have at most 5 active loans
- Blocked users cannot borrow
- Return a book and restore the available copy count
- An overdue loan is charged 0.50 per day in `Loan.calculateFine()`

Storage

- Books, users, and loans are saved with Java serialization through `AbstractFileRepository`
- `library-data.ser` is in the repository, but the current source does not open that file by itself

There is also a `DashboardStats` model for counts such as users, copies, active loans, and overdue loans. Nothing in the menu shows it yet.

## Tech stack

- Java
- No Maven or Gradle build. The project is an IntelliJ IDEA module (`Library.iml`)
- Data files on disk, not a database


## Requirements

- JDK 17 or newer
- IntelliJ IDEA, if you want to open the existing module

## Run

There is no run command yet. Open the folder in IntelliJ IDEA and fix the missing menu layer before launching `Main`.

The menu that the code is aiming for:

1. Add books
2. List all books
3. Search books
4. Update books
5. Delete books
6. Register member
7. List members
8. Borrow book
9. Return book
10. View loan records
0. Save and exit

## Still to do

- Add the missing `LibraryService` so `Main` compiles
- Connect the console menu to `BookService`, `UserService`, `LoanService`, and `AuthService`
- Show dashboard stats
- Add a real build file if the project should build outside IntelliJ


