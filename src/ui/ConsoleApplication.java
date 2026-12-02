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
            System.out.println("\n 1. Login");
            System.out.println("0. Exit");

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
        String password = input.readRequired("Password");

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
            System.out.println("1. Add book");
            System.out.println("2. List books");
            System.out.println("3. Search books");
            System.out.println("4. Update book");
            System.out.println("5. Delete book");
            System.out.println("6. Add user");
            System.out.println("7. List user");
            System.out.println("8. Edit user");
            System.out.println("9. Block user");
            System.out.println("10. Unblock user");
            System.out.println("11. Delete user");
            System.out.println("12. User profile");
            System.out.println("13. Borrow book");
            System.out.println("14. Return book");
            System.out.println("15. Loan Records");
            System.out.println("16. User Loan history");
            System.out.println("17. Dashboard");
            System.out.println("18. Changer password");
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
                    case 9 -> userService.blockUser(input.readRequired("Username: "));
                    case 10 -> userService.unblockUser(input.readRequired("Username: "));
                    case 11 -> deleteUser();
                    case 12 -> showUserProfile();
//                    case 13 -> borrowBook(currentUser, true);
//                    case 14 -> returnBook(currentUser, true);
//                    case 15 -> listLoans();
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

    }

    private void changePassword(User currentUser) {

    }

    private void dashboard() {

    }

    private void userLoanHistory() {

    }

    private void deleteUser() {

    }

    private void editUser() {

    }

    private void listUser() {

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
//                    case 3 -> borrowBook(user, false);
//                    case 4 -> returnBook(user, false);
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

    }

    private void addUser() {

    }

    private void showProfile(User user) {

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
        String q = input.readRequired("Search by title, author, ISBN or category: ");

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

        if (b == null) {
            return;
        }
        System.out.println("Press enter to keep the current value.");

        String title = GeneralUtil.getInstance().readLine("Title[" + b.getTitle() + "]");
        String author = GeneralUtil.getInstance().readLine("Author[" + b.getAuthor() + "]");
        String category = GeneralUtil.getInstance().readLine(("Category [" + b.getCategory() + "]"));

        if (!title.isBlank()) {
            b.setTitle(title);
        }

        if (!author.isBlank()) {
            b.setAuthor(author);
        }

        if (!category.isBlank()) {
            b.setCategory(category);
        }

        int total = GeneralUtil.getInstance().readInt("Total copies [" + b.getTotalCopies() + "]:", b.getTotalCopies() - b.getAvailableCopies(), 100000, true);

        if (total != Integer.MIN_VALUE) {
            b.setTotalCopies(total);

        }
        bookService.updateBook(
                isbn,
                title,
                author,
                category,
                total
        );
    }

//    public void listMembers() {
//        if (LIBRARY.getMember().isEmpty()) {
//            System.out.println("No members registered");
//            return;
//        }
//        System.out.printf("%-14s %-26s %-30s %-16s%n", "MEMBER ID", "NAME", "EMAIL", "PHONE");
//        for (User m : LIBRARY.getMember().values()) {
//            System.out.printf("%-14s %-26s %-30s %-16s%n", m.getId(), GeneralUtil.getInstance().clip(m.getName(), 25), GeneralUtil.getInstance().clip(m.getEmail(), 29), GeneralUtil.getInstance().clip(m.getPhone(), 15));
//        }
//    }
//
//    public void borrowBook(User currentUser, boolean admin) {
//        String memberId = GeneralUtil.getInstance().readNonEmpty("Member ID:");
//        User member = LIBRARY.getMember().get(memberId);
//
//        if (member == null) {
//            System.out.println("Member not found.Register the member to borrow books");
//            return;
//        }
//        Book book = findBook();
//        if (book == null) {
//            return;
//        }
//        if (book.getAvailableCopies() < 1) {
//            System.out.println("No available copies");
//            return;
//        }
//        if (LIBRARY.activeLoansFor(memberId, book.getIsbn()) >= 1) {
//            System.out.println("You have already taken this book");
//            return;
//        }
//        if (LIBRARY.activeLoanCountFor(memberId) >= 5) {
//            System.out.println("Loan limit reached(Max5)");
//            return;
//        }
//
//        LIBRARY.setNextLoanNumber(LIBRARY.getNextLoanNumber() + 1);
//
//        String loanId = "L" + (LIBRARY.getNextLoanNumber());
//        LocalDate today = LocalDate.now();
//        Loan loan = new Loan(loanId, memberId, book.getIsbn(), today, today.plusDays(4));
//        LIBRARY.getLoans().put(loanId, loan);
//        book.setAvailableCopies(book.getAvailableCopies() - 1);
//        saveAndConfirm("Loan creates. Loan ID:" + loanId + ", due date:" + loan.getDueDate());
//    }
//
//    public void returnBook(User currentUser, boolean admin) {
//        String loanId = GeneralUtil.getInstance().readNonEmpty("Loan ID: ");
//        Loan loan = LIBRARY.getLoans().get(loanId);
//
//        if (loan == null) {
//            System.out.println("Loan record not foud");
//            return;
//        }
//        if (loan.getReturnDate() != null) {
//            System.out.println("This loan has already been returned on" + loan.getReturnDate());
//            return;
//        }
//        loan.setReturnDate(LocalDate.now());
//        Book book = LIBRARY.getBooks().get(loan.getIsbn());
//        if (book != null) {
//            book.setAvailableCopies(book.getAvailableCopies() + 1);
//        }
//        long overdueDays = Math.max(0, ChronoUnit.DAYS.between(loan.getDueDate(), loan.getReturnDate()));
//        double fine = overdueDays * 0.50;
//        System.out.printf("Book returned. Overdue days %d | Indicative fine: %.2f%n", overdueDays, fine);
//        saveAndConfirm("Return recorded.");
//    }
//
//    public void listLoans() {
//        if (LIBRARY.getLoans().isEmpty()) {
//            System.out.println("No loan records");
//            return;
//        }
//        System.out.printf("%-8s %-14s %-16s %-12s %-12s %-12s%n", "LOAN ID", "MEMBER", "ISBN", "BORROWED", "DUE", "RETURNED");
//        for (Loan l : LIBRARY.getLoans().values()) {
//            System.out.printf("%-8s %-14s %-16s %-12s %-12s %-12s%n", l.getId(), l.getUsername(), l.getIsbn(), l.getBorrowDate(), l.getDueDate(), l.getReturnDate() == null ? "NO" : l.getReturnDate().toString());
//        }
//    }
//
//    public void registerMember() {
//        String id = GeneralUtil.getInstance().readNonEmpty(("Member ID:"));
//        if (LIBRARY.getMember().containsKey(id)) {
//            System.out.println("Member ID already exists.");
//            return;
//        }
//        String name = GeneralUtil.getInstance().readNonEmpty("Full name:");
//        String email = GeneralUtil.getInstance().readNonEmpty("Email:");
//        String phone = GeneralUtil.getInstance().readNonEmpty("Phone: ");
//        LIBRARY.getMember().put(id, new User(id, name, email, phone));
//        saveAndConfirm("Member registered.");
//    }

}