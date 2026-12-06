# Library Management System

A Java console app for a small library. An administrator manages the catalog and members. A member can browse books, borrow them, and return them. Books, users, and loans are saved on disk.

The app is usable from the console. It has no Maven or Gradle build yet.

## Features

Catalog

- Add, list, search, update, and delete books
- A book has an ISBN, title, author, category, total copies, and available copies
- Search matches title, author, ISBN, or category
- A book with an active loan cannot be deleted

Accounts

- Log in as an administrator or a member
- Add, edit, block, unblock, and delete users
- Roles are `ADMIN` and `USER`
- Profile shows contact details, last login, and borrow counts
- Change your own password
- Passwords are stored as a PBKDF2-HMAC-SHA256 hash

Loans

- Borrow a book for 14 days
- A user can have at most 5 active loans
- A blocked user cannot borrow
- Return a book by loan id
- Loan history shows overdue days and a fine of 0.50 per day

Dashboard

- The admin menu shows user, book, and loan totals, including overdue loans and how much of the collection is out

## Default login

On the first start, if there are no users yet, the app creates an administrator:

- Username: `admin`
- Password: `Admin123!`

## Requirements

- JDK 21 or newer. `src/Main.java` uses an instance `main` method
- IntelliJ IDEA, to open the existing module

## Run

1. Open the project folder in IntelliJ IDEA.
2. Mark `src` as the sources root if it is not already.
3. Run `src/Main.java`.
4. Choose `1` to log in, or `0` to exit.

The working directory should be the project folder. The app writes its data next to that folder.

## Data

Data is Java serialization, not a database. Files are created on first save:

- `data/user.dat`
- `data/books.dat`
- `data/loans.dat`

`library-data.ser` in the project root is not used by the current app.

## Menus

Start

1. Login
0. Exit

Admin

1. Add book
2. List books
3. Search books
4. Update book
5. Delete book
6. Add user
7. List users
8. Edit user
9. Block user
10. Unblock user
11. Delete user
12. User profile
13. Borrow book
14. Return book
15. Loan records
16. User loan history
17. Dashboard
18. Change password
0. Log out

Member

1. List books
2. Search books
3. Borrow book
4. Return book
5. My profile
6. My loan history
7. Change password
0. Log out

## Project structure



