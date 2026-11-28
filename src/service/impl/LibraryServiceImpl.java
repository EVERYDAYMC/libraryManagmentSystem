package service.impl;

import model.*;
import service.LibraryService;
import utils.GeneralUtil;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class LibraryServiceImpl implements LibraryService {

    private static final Library LIBRARY = Library.load("library-data.ser");

    @Override
    public void addBook() {
        System.out.println("Please add your book");

        String isbn = GeneralUtil.getInstance().readNonEmpty("ISBN: ");


        if (LIBRARY.getBooks().containsKey(isbn)){
            System.out.println("A book with this ISBN already exists");
            return;
        }
        String title = GeneralUtil.getInstance().readNonEmpty(("Title:"));
        String author = GeneralUtil.getInstance().readNonEmpty("Author:");
        String category = GeneralUtil.getInstance().readNonEmpty("Category:");

        int copies = GeneralUtil.getInstance().readInt("Number of copies",1,100000);

        LIBRARY.getBooks().put(isbn, new Book(isbn, title,author,category,copies));
        saveAndConfirm("Book added");
    }

    @Override
    public void removeBook() {
        Book b  = findBook();
        if (b == null) {
            return;
        }

        if (LIBRARY.activeLoanCountFor(b.getIsbn()) > 0){
            System.out.println("Cannot delete this book");
            return;
        }
        if (GeneralUtil.getInstance().confirm("Delete" + b.getTitle() + "? (y/n):")) {
            LIBRARY.getBooks().remove(b.getIsbn());
            saveAndConfirm("Book deleted.");
        }
    }

    @Override
    public void listBooks() {
        if (LIBRARY.getBooks().isEmpty()) {
            System.out.println("No books found");
            return;
        }

        System.out.printf("%-16s %-28s %-20s %-16s %8s %8s%n", "ISBN", "TITLE", "AUTHOR", "Category", "TOTAL", "AVAILABLE");

        for (Book b : LIBRARY.getBooks().values())
            System.out.printf("%-16s %-28s %-20s %-16s %8d %8d%n" , b.getIsbn(), GeneralUtil.getInstance().clip(b.getTitle(), 27), GeneralUtil.getInstance().clip(b.getAuthor(), 19), GeneralUtil.getInstance().clip(b.getCategory(), 15), b.getTotalCopies(),b.getAvailableCopies());

    }

    @Override
    public void searchBooks() {
        String q = GeneralUtil.getInstance().readNonEmpty("Search by title, author, ISBN or category: ");

        boolean found = false;

        for (Book b : LIBRARY.getBooks().values()){
            if (b.getTitle().toLowerCase().contains(q) || b.getAuthor().toLowerCase().contains(q) || b.getIsbn().toLowerCase().contains(q) || b.getCategory().toLowerCase().contains(q)) {
                System.out.printf("%s | %s | %s | available %d/%d%n", b.getIsbn(), b.getAuthor(), b.getTitle(), b.getAvailableCopies(), b.getTotalCopies());
                found = true;
            }
        }
        if (!found) {
            System.out.println("No matching books.");
        }
    }

    @Override
    public void updateBook() {
        Book b = findBook();

        if (b == null) {
            return;
        }
        System.out.println("Press enter to keep the current value.");

        String title = GeneralUtil.getInstance().readLine("Title[" + b.getTitle() + "]");
        String author = GeneralUtil.getInstance().readLine("Author[" + b.getAuthor() + "]");
        String category = GeneralUtil.getInstance().readLine(("Category [" + b.getCategory() + "]"));

        if (!title.isBlank()){
            b.setTitle(title);
        }

        if (!author.isBlank()){
            b.setAuthor(author);
        }

        if (!category.isBlank()) {
            b.setCategory(category);
        }

        int total = GeneralUtil.getInstance().readInt("Total copies [" + b.getTotalCopies() + "]:" , b.getTotalCopies() - b.getAvailableCopies(), 100000, true);

        if (total != Integer.MIN_VALUE) {
            b.setTotalCopies(total);
            b.setAvailableCopies(total - LIBRARY.activeLoanCountFor((b.getIsbn())));
        }
        saveAndConfirm("Book updated.");
    }

    @Override
    public void listMembers() {
        if (LIBRARY.getMember().isEmpty()) {
            System.out.println("No members registered");
            return;
        }
        System.out.printf("%-14s %-26s %-30s %-16s%n", "MEMBER ID", "NAME", "EMAIL", "PHONE");
        for (User m : LIBRARY.getMember().values()) {
            System.out.printf("%-14s %-26s %-30s %-16s%n", m.getId(),  GeneralUtil.getInstance().clip(m.getName(),25), GeneralUtil.getInstance().clip(m.getEmail(), 29), GeneralUtil.getInstance().clip(m.getPhone(), 15));
        }
    }

    @Override
    public void borrowBook() {
        String memberId = GeneralUtil.getInstance().readNonEmpty("Member ID:");
        User member = LIBRARY.getMember().get(memberId);

        if (member == null) {
            System.out.println("Member not found.Register the member to borrow books");
            return;
        }
        Book book = findBook();
        if (book == null) {
            return;
        }
        if (book.getAvailableCopies() < 1) {
            System.out.println("No available copies");
            return;
        }
        if (LIBRARY.activeLoansFor(memberId, book.getIsbn()) >= 1){
            System.out.println("You have already taken this book");
            return;
        }
        if (LIBRARY.activeLoanCountFor(memberId) >= 5) {
            System.out.println("Loan limit reached(Max5)");
            return;
        }

        LIBRARY.setNextLoanNumber(LIBRARY.getNextLoanNumber()+1);

        String loanId = "L" + (LIBRARY.getNextLoanNumber());
        LocalDate today = LocalDate.now();
        Loan loan = new Loan (loanId, memberId, book.getIsbn(), today, today.plusDays(4));
        LIBRARY.getLoans().put(loanId, loan);
        book.setAvailableCopies(book.getAvailableCopies()-1);
        saveAndConfirm("Loan creates. Loan ID:" + loanId + ", due date:" + loan.getDueDate());
    }

    @Override
    public void returnBook() {
        String loanId = GeneralUtil.getInstance().readNonEmpty("Loan ID: ");
        Loan loan = LIBRARY.getLoans().get(loanId);

        if (loan == null) {
            System.out.println("Loan record not foud");
            return;
        }
        if (loan.getReturnDate() != null) {
            System.out.println("This loan has already been returned on" + loan.getReturnDate());
            return;
        }
        loan.setReturnDate(LocalDate.now());
        Book book = LIBRARY.getBooks().get(loan.getIsbn());
        if (book != null) {
            book.setAvailableCopies(book.getAvailableCopies() + 1);
        }
        long overdueDays = Math.max(0, ChronoUnit.DAYS.between(loan.getDueDate(), loan.getReturnDate()));
        double fine = overdueDays * 0.50;
        System.out.printf("Book returned. Overdue days %d | Indicative fine: %.2f%n",  overdueDays, fine);
        saveAndConfirm("Return recorded.");
    }

    @Override
    public void listLoans() {
        if (LIBRARY.getLoans().isEmpty()) {
            System.out.println("No loan records");
            return;
        }
        System.out.printf("%-8s %-14s %-16s %-12s %-12s %-12s%n", "LOAN ID", "MEMBER", "ISBN", "BORROWED", "DUE", "RETURNED");
        for (Loan l : LIBRARY.getLoans().values()) {
            System.out.printf("%-8s %-14s %-16s %-12s %-12s %-12s%n", l.getId(), l.getUsername(),l.getIsbn(),l.getBorrowDate(),l.getDueDate(),l.getReturnDate() == null ? "NO" : l.getReturnDate().toString());
        }
    }

    @Override
    public void registerMember() {
        String id = GeneralUtil.getInstance().readNonEmpty(("Member ID:"));
        if (LIBRARY.getMember().containsKey(id)){
            System.out.println("Member ID already exists.");
            return;
        }
        String name = GeneralUtil.getInstance().readNonEmpty("Full name:");
        String email = GeneralUtil.getInstance().readNonEmpty("Email:");
        String phone = GeneralUtil.getInstance().readNonEmpty("Phone: ");
        LIBRARY.getMember().put(id, new User(id,name,email,phone));
        saveAndConfirm("Member registered.");
    }

    private Book findBook() {
        String isbn = GeneralUtil.getInstance().readNonEmpty("Book ISBN :");
        Book b = LIBRARY.getBooks().get(isbn);
        if (b == null) {
            System.out.println("Book not found");
        }
        return b;
    }

    private void saveAndConfirm(String message){
        LIBRARY.save("library-data.ser");
        System.out.println(message);
    }
}
