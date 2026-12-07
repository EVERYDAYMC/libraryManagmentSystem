package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Loan implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String username;
    private String isbn;

    private LocalDate borrowDate;
    private LocalDate dueDate;
    private  LocalDate returnDate;

    public  Loan(){

    }

    public Loan(String id, String username ,String isbn, LocalDate borrowDate, LocalDate dueDate) {
        this.id = id;
        this.username = username;
        this.isbn = isbn;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
    }

    public boolean isActive() {
        return returnDate == null;
    }

    public boolean isOverdue() {
        return isActive() && LocalDate.now().isAfter(dueDate);
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    public void markReturned() {
        if (!isActive()) {
            throw new IllegalStateException("Loan is already returned");
        }
        returnDate = LocalDate.now();
    }

    public long getOverdueDays() {
        LocalDate end = returnDate == null ? LocalDate.now() : returnDate;
        return Math.max(0, ChronoUnit.DAYS.between(dueDate, end));
    }

    public double calculateFine() {
        return getOverdueDays() * 0.50;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String memberID) {
        this.username = memberID;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(LocalDate borrowDate) {
        this.borrowDate = borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }
}
