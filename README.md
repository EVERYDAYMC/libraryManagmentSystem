# 📚 Library Management System

A Java console application for a small library. An administrator manages the catalog and the members, and a member can find, borrow and return books. All data is saved to disk, so nothing is lost after a restart.

> Capstone project · Programming Concepts and Application Development · Inha University in Tashkent · Fall 2026

## 👥 Team

| Full name | Student ID | Role |
|---|---|---|
| Oybekov Botirbek | b0610079 | Team lead |
| Adhamov Muhammadaziz | b0610057 | Developer |
| Rajabov Abduloh | b0610047 | Developer |
| Sadikov Saidakbarhon | b0610051 | Developer |

## ❓ The problem

A library that keeps its records on paper quickly loses track of three things:

- **Books:** how many copies of a book are on the shelf right now?
- **Members:** who may borrow books, and who is blocked?
- **Loans:** who has which book, and who is already late?

## 💡 What the program does

Library Management System keeps every book, member and loan in one place:

- the **administrator** adds books and users, blocks users, records loans and sees a dashboard of the whole library;
- a **member** searches the catalog, borrows and returns books, and sees their own loan history;
- the program checks the library rules by itself: a loan period of 14 days, at most 5 books per member, and a fine of 0.50 for every day a book is late.

## ✨ Main features

**Catalog**
- Add, list, search, update and delete books
- A book has an ISBN, title, author, category, total copies and available copies
- Search by title, author, ISBN or category
- A book with an active loan cannot be deleted

**Accounts**
- Log in as an administrator (`ADMIN`) or a member (`USER`); each role has its own menu
- Add, edit, block, unblock and delete users
- A blocked user cannot log in or borrow books
- Profile with contact details, last login and borrow counts
- Change your own password (at least 6 characters)
- Passwords are stored only as a salted **PBKDF2-HMAC-SHA256** hash (120 000 iterations)

**Loans**
- Borrow a book for 14 days; a member can have at most 5 active loans
- Return a book by its loan ID
- Loan history shows overdue days and the fine (0.50 per day)

**Dashboard**
- Totals for users, books and loans, overdue loans and how much of the collection is borrowed

## 🖼️ Screenshots

**Login and the admin menu**

![Login and admin menu](screenshots/01_login_admin_menu.png)

**Book catalog**

![Book list](screenshots/02_books_list.png)

**Borrowing a book and the library rules**

![Borrowing and rules](screenshots/03_borrow_and_rules.png)

**Admin dashboard**

![Dashboard](screenshots/04_dashboard.png)

**Login checks**

![Login errors](screenshots/05_login_errors.png)

## 🛠️ How to build and run

### Requirements

- **JDK 25** or newer. `src/Main.java` uses a compact source file with an instance `void main()` method, which is a standard feature since Java 25.
- No external libraries. No Maven or Gradle is needed.

### Option 1: terminal (macOS / Linux)

Run these commands from the project folder:

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out Main
```

### Option 2: terminal (Windows)

```bat
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
java -cp out Main
```

### Option 3: IntelliJ IDEA

1. Open the project folder in IntelliJ IDEA.
2. Make sure `src` is marked as the sources root and the project SDK is JDK 25.
3. Run `src/Main.java`.

### First start

1. Choose `1` to log in or `0` to exit.
2. On the first start, when there are no users yet, the program creates a default administrator account with the username `admin`. Ask the team for its password.
3. Log in as `admin`, add books and members, and then log in as a member to borrow books.

## 🗂️ Project structure

```
src/
├── Main.java                  starts the application
├── config/ApplicationContext  creates and connects services and repositories
├── ui/ConsoleApplication      admin menu, member menu, input and error messages
├── service/                   AuthService, UserService, BookService, LoanService (+ impl/)
├── repository/                Repository<T, ID> and file repositories (impl/)
├── model/                     Book, User, Loan, Role, DashboardStats
└── utils/                     PasswordUtil, InputUtil, ConsoleFormatter, GeneralUtil
```

The menu never touches the files directly: it calls a **service**, the service applies the rules and calls a **repository**, and the repository saves the data.

## 💾 Data storage

Data is saved with Java serialization. The files are created in the `data/` folder on the first save:

- `data/user.dat`
- `data/books.dat`
- `data/loans.dat`

The `data/` folder is created at run time and is not part of the repository.

## 🧩 OOP in this project

| Idea | Where to see it |
|---|---|
| Encapsulation | private fields; `Book.borrowCopy()` refuses to go below zero copies |
| Inheritance | `FileBookRepository`, `FileUserRepository` and `FileLoanRepository` extend the abstract `AbstractFileRepository` |
| Polymorphism | the menu works with interfaces such as `BookService`; `BookServiceImpl` does the work |
| Exceptions | services throw `IllegalStateException` / `IllegalArgumentException`, and the menu catches them and prints a clear message |

## 📊 Presentation

The project presentation is in the [`presentation/`](presentation/) folder:

- [Library_Management_System.pptx](presentation/Library_Management_System.pptx)
- [Library_Management_System.pdf](presentation/Library_Management_System.pdf)

## 📄 License

This project is released under the Educational Community License. See [LICENSE](LICENSE).
