package ui;

import config.ApplicationContext;
import model.Book;
import model.Loan;
import model.Role;
import model.User;
import service.AuthService;
import service.BookService;
import service.LoanService;
import service.UserService;
import utils.ConsoleFormatter;
import utils.GeneralUtil;
import utils.InputUtil;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Scanner;

public class ConsoleApplication {

    private final AuthService authService;
    private final UserService userService;
    private final BookService bookService;
    private final LoanService loanService;

    private final InputUtil input;

    public ConsoleApplication(ApplicationContext context) {
        this.authService = context.getAuthService();
        this.userService = context.getUserService();
        this.bookService = context.getBookService();
        this.loanService = context.getLoanService();

        this.input = new InputUtil(new Scanner(System.in));
    }

    public void start() {
        ConsoleFormatter.header("Library Mangement System");

        while (true) {
            System.out.println("\n\uD83D\uDEAA1. Login");
            System.out.println("❌0. Exit");

            int choice = input.readInt("Choose: ", 0, 1);

            if (choice == 0) {
                System.out.println("Goodbye");
                return;
            }

            login();
        }
    }

    private void login() {
        ConsoleFormatter.header("Login");

        String username = input.readRequired("Username: ");
        String password = input.readRequired("Password: ");

        try {
            User user = authService.login(username, password);
            System.out.println("Welcome, " + user.getFullName());
            runSession(user);
        } catch (RuntimeException e) {
            System.out.println("Login failed " + e.getMessage());
        }
    }

    private void runSession(User user) {
        if (user.getRole() == Role.ADMIN) {
            runAdminMenu(user);
        } else {
            runUserMenu(user);
        }
    }

    private void runAdminMenu(User currentUser) {
        while (true) {
            ConsoleFormatter.header("Admin menu");
            System.out.println("1. +Add book");
            System.out.println("2.\uD83D\uDCCB List books");
            System.out.println("3. \uD83D\uDD0DSearch books");
            System.out.println("4. ✏\uFE0FUpdate book");
            System.out.println("5. \uD83D\uDDD1\uFE0FDelete book");
            System.out.println("6. Add user");
            System.out.println("7. List user");
            System.out.println("8. Edit user");
            System.out.println("9. \uD83D\uDD12Block user");
            System.out.println("10.\uD83D\uDD13 Unblock user");
            System.out.println("11. Delete user");
            System.out.println("12. User profile");
            System.out.println("13. Borrow book");
            System.out.println("14. Return book");
            System.out.println("15. Loan Records");
            System.out.println("16. User Loan history");
            System.out.println("17.\uD83D\uDCCA Dashboard");
            System.out.println("18. Change password");
            System.out.println("0. Log out");

            int choice = input.readInt("Choose: ", 0, 18);

            try {
                switch (choice) {
                    case 1 -> addBook();
                    case 2 -> listBooks();
                    case 3 -> searchBooks();
                    case 4 -> updateBook();
                    case 5 -> deleteBook();
                    case 6 -> addUser();
                    case 7 -> listUser();
                    case 8 -> editUser();
                    case 9 -> {
                        userService.blockUser(input.readRequired("Username: "));
                        System.out.println("User is blocked");
                    }
                    case 10 -> {
                        userService.unblockUser(input.readRequired("Username: "));
                        System.out.println("User is unblock");
                    }
                    case 11 -> deleteUser();
                    case 12 -> showUserProfile();
                    case 13 -> borrowBook(currentUser, true);
                    case 14 -> returnBook(currentUser, true);
                    case 15 -> listLoans();
                    case 16 -> userLoanHistory();
                    case 17 -> dashboard();
                    case 18 -> changePassword(currentUser);
                    case 0 -> {
                        System.out.println("Logged out.");
                        return;
                    }
                }
                if (choice != 0) {
                    input.pause();
                }
            } catch (RuntimeException e) {
                System.out.println("Operation failed: " + e.getMessage());
                input.pause();
            }
        }
    }

    private void showUserProfile() {
        String username = input.readRequired("Username: ");
        showProfile(userService.getUser(username));
    }

    private void changePassword(User user) {
    String current = input.readRequired("Current password: ");
    String next = input.readRequired("New password");

    authService.changePassword(user, current , next);

        System.out.println("Password changed.");
    }

    private void dashboard() {
    var stats = userService.getDashboardStats();

    ConsoleFormatter.header("LIBRARY DASHBOARD");

        System.out.println("USERS");
        System.out.println("Total users: " + stats.getTotalUsers());
        System.out.println("Active loans: " + stats.getActiveLoans());
        System.out.println("Blocked users: " + stats.getBlockedUsers());
        System.out.println("Adminastrators: " + stats.getAdminUsers());

        System.out.println("\nLoans");
        System.out.println("Total loans: " + stats.getTotalLoans());
        System.out.println("Active loans: " + stats.getActiveLoans());
        System.out.println("Returned loans: " + stats.getReturnedLoans());
        System.out.println("Overdue loans: " + stats.getOverdueLoans());

        System.out.println("\nBOOKS");
        System.out.println("Book titles: " + stats.getTotalBookTitles());
        System.out.println("Total copies: " + stats.getTotalCopies());
        System.out.println("Available copies " + stats.getAvailableCopies());
        System.out.println("Borrowed copies " + stats.getBorrowedCopies());
        System.out.printf("Collection usage: %.1f%%%n",
                stats.getCollectionUsagePercent());
    }

    private void listLoans() {
        ConsoleFormatter.header("LOAN RECORDS");

        loanService.getAllLoans().forEach(loan -> System.out.printf("%-8s %-15s %-15s %-12s %-12s %-12s%n",
                loan.getId(),
                loan.getUsername(),
                loan.getIsbn(),
                loan.getBorrowDate(),
                loan.getDueDate(),
                loan.getReturnDate(),
                loan.getReturnDate() == null
                            ? "ACTIVE"
                            : loan.getReturnDate()
              )
        );
    }

    private void userLoanHistory() {
    String username = input.readRequired("Username: ");

    loanService.getLoansForUser(username)
            .forEach(this::printLoan);
    }

    private void printLoan(Loan loan) {
        System.out.println("----------");
        System.out.println("Loan ID: " + loan.getId());
        System.out.println("ISBN: " + loan.getIsbn());
        System.out.println("Borrowed: " + loan.getBorrowDate());
        System.out.println("Due: " + loan.getDueDate());
        System.out.println("Returned: " + (loan.getReturnDate() == null ? "Not returned" : loan.getReturnDate()));
        System.out.println("Overdue: " + loan.getOverdueDays() + " days");
        System.out.printf("Fine: %.2f%n", loan.calculateFine());

    }

    private void deleteUser() {
     String username = input.readRequired("Username: ");

     if (input.confirm("Delete user? (y/n)")) {
         userService.deleteUser(username);
         System.out.println("User deleted");
     }
    }

    private void editUser() {
     String username = input.readRequired("Username: ");
     User user = userService.getUser(username);

     String name = input.readLine(
             "Name [" + user.getFullName() + "]: "
     );
     String email = input.readLine(
             "Email [" + user.getEmail() + "]: "
     );
     String phone = input.readLine(
             "Phone [" + user.getPhone() + "]: "
     );

     if (name.isBlank()) name = user.getFullName();
     if (email.isBlank()) email = user.getEmail();
     if (phone.isBlank()) phone = user.getPhone();

     Role role = input.confirm("Change role? (y/n): ") ? readRole() : user.getRole();

     userService.updateUser(
             username,
             name,
             email,
             phone,
             role
     );

     if (input.confirm("Reset password? (y/n): ")) {
         String password = input.readRequired("New password");
         userService.resetPassword(username, password);
     }
        System.out.println("User updated");
    }

    private void listUser() {
        ConsoleFormatter.header("Users");

        System.out.printf(
                "%-16s %-24s %-28s %-8s %10s %8s %8s%n",
                "USERNAME",
                "NAME",
                "EMAIL",
                "ROLE",
                "STATUS",
                "BORROWED",
                "RETURNED"
        );

        userService.getAllUsers().forEach(u ->
                System.out.printf("%-16s %-24s %-28s %-8s %10s %8d %8d%n",
                        ConsoleFormatter.clip(u.getUsername(),15),
                        ConsoleFormatter.clip(u.getFullName(), 23),
                        ConsoleFormatter.clip(u.getEmail(), 27),
                        u.getRole(),
                        u.isBlocked() ? "BLOCKED" : "ACTIVE",
                        userService.totalBorrowed(u.getUsername()),
                        userService.totalReturned(u.getUsername())

                ));
    }

    private void runUserMenu(User user) {
        while (true) {
            ConsoleFormatter.header("User menu");
            System.out.println("1. List books");
            System.out.println("2. Search books");
            System.out.println("3. Borrow book");
            System.out.println("4. Return book");
            System.out.println("5. My profile");
            System.out.println("6. My loan history");
            System.out.println("7. Change password");
            System.out.println("0. Log out");

            int choice = input.readInt("Choose: ", 0, 7);

            try {
                switch (choice) {
                    case 1 -> listBooks();
                    case 2 -> searchBooks();
                    case 3 -> borrowBook(user, false);
                    case 4 -> returnBook(user, false);
                    case 5 -> showProfile(user);
                    case 6 -> showUserLoans(user);
                    case 7 -> changePassword(user);
                    case 0 -> {
                        System.out.println("Logged out.");
                        return;
                    }
                }
                if (choice != 0) {
                    input.pause();
                }
            } catch (RuntimeException e) {
                System.out.println("Operation failed: " + e.getMessage());
                input.pause();
            }
        }
    }

    private void showUserLoans(User user) {
    ConsoleFormatter.header("MY LOAN HISTORY");

    loanService.getLoansForUser(user.getUsername()).forEach(this::printLoan);
    }

    private Role readRole() {
        System.out.println("1.USER");
        System.out.println("2.ADMIN");

        return input.readInt("Role: ",1,2) == 1 ? Role.USER : Role.ADMIN;
    }

    private void addUser() {
    String username = input.readRequired("Username: ");
    String name = input.readRequired("Full name: ");
    String email = input.readRequired("Email: ");
    String phone = input.readLine("Phone: ");
    String password = input.readRequired("Password: ");

    Role role = readRole();

    userService.createUser(
            username,
            name,
            email,
            phone,
            password,
            role
    );
        System.out.println("User created");
    }

    private void showProfile(User user) {
        ConsoleFormatter.header("PROFILE");

        System.out.println("Username: " + user.getUsername());
        System.out.println("Name: " + user.getFullName());
        System.out.println("Email: " + user.getEmail());
        System.out.println("Phone: " + user.getPhone());
        System.out.println("Role: " + user.getRole());
        System.out.println("Status: " + (user.isBlocked() ? "BLOCKED" : "ACTIVE"));
        System.out.println("Last login: " + user.getLastLogin());
        System.out.println("Total borrowed: " + userService.totalBorrowed(user.getUsername()));
        System.out.println("Total returned: " + userService.totalReturned(user.getUsername()));
        System.out.println("Currently out: " + userService.activeBorrowed(user.getUsername()));
    }

    private void borrowBook(User currentUser, boolean admin) {
        String username = admin
                ? input.readRequired("Borrow username:")
                : currentUser.getUsername();

        String isbn = input.readRequired("Book ISBN: ");

        var loan = loanService.borrowBook(username, isbn);

        System.out.println(
                "Book borrowed successfully."
                + " Loan ID: " + loan.getId()
                + ", due:" + loan.getDueDate()
        );
    }

    private void returnBook(User currentUser, boolean admin) {
        String loanId = input.readRequired("Loan ID: ");

        loanService.returnBook(
                loanId,
                currentUser.getUsername(),
                admin
        );
        System.out.println("Book returned successfully");
    }
    private void addBook() {
        String isbn = input.readRequired("ISBN: ");
        String title = input.readRequired("Title: ");
        String author = input.readRequired("Author: ");
        String category = input.readRequired("Category: ");
        int copies = input.readInt("Copies: ", 1, 100000);

        bookService.addBook(
                isbn,
                title,
                author,
                category,
                copies
        );

        System.out.println("Book added.");
    }

    private void listBooks() {
        ConsoleFormatter.header("Books");

        System.out.printf(
                "%-15s %-25s %-20s %-15s %8s %10s%n",
                "ISBN",
                "TITLE",
                "AUTHOR",
                "CATEGORY",
                "TOTAL",
                "AVAILABLE"
        );

        bookService.getAllBooks().forEach(b ->
                System.out.printf(
                        "%-15s %-25s %-20s %-15s %8s %10d%n",
                        ConsoleFormatter.clip(b.getIsbn(), 14),
                        ConsoleFormatter.clip(b.getTitle(), 24),
                        ConsoleFormatter.clip(b.getAuthor(), 19),
                        ConsoleFormatter.clip(b.getCategory(), 14),
                        b.getTotalCopies(),
                        b.getAvailableCopies()
                ));
    }

    public void deleteBook() {
        String isbn = input.readRequired("ISBN: ");
        if (input.confirm("Delete this book? (y/n): ")) {
            bookService.deleteBook(isbn);
            System.out.println("Book deleted");
        }
    }

    public void searchBooks() {
        String q = input.readRequired("Search by title, author, ISBN or category: ").toLowerCase();

        boolean found = false;

        for (Book b : bookService.search(q)) {
            if (b.getTitle().toLowerCase().contains(q) || b.getAuthor().toLowerCase().contains(q) || b.getIsbn().toLowerCase().contains(q) || b.getCategory().toLowerCase().contains(q)) {
                System.out.printf("%s | %s | %s | available %d/%d%n", b.getIsbn(), b.getAuthor(), b.getTitle(), b.getAvailableCopies(), b.getTotalCopies());
                found = true;
            }
        }
        if (!found) {
            System.out.println("No matching books.");
        }
    }

    public void updateBook() {
        String isbn = input.readRequired("ISBN: ");
        var b = bookService.getBook(isbn);

        System.out.println("Press enter to keep the current value.");

        String title = GeneralUtil.getInstance().readLine("Title[" + b.getTitle() + "]");
        String author = GeneralUtil.getInstance().readLine("Author[" + b.getAuthor() + "]");
        String category = GeneralUtil.getInstance().readLine(("Category [" + b.getCategory() + "]"));

        if (title.isBlank()) {
            title = b.getTitle();
        }

        if (author.isBlank()) {
            author = b.getAuthor();
        }

        if (category.isBlank()) {
            category = b.getCategory();
        }

        int copies = input.readInt(
                "Total copies [" + b.getTotalCopies() + "]: ",0,100000
        );

        if (copies == 0 ){
            copies = b.getTotalCopies();
        }

        bookService.updateBook(
                isbn,
                title,
                author,
                category,
                copies
        );
    }
}