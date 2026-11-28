package model;

import java.io.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class Library implements Serializable {

    private static final long serialVersionUID = 1L;
    private Map<String, Book> books = new LinkedHashMap<>();
    private Map<String, User> user = new LinkedHashMap<>();
    private Map<String, Loan> loans = new LinkedHashMap<>();

    private int nextLoanNumber = 1;

    public Map<String, Book> getBooks() {
        return books;
    }

    public void setBooks(Map<String, Book> books) {
        this.books = books;
    }

    public Map<String, User> getUser() {
        return user;
    }

    public void setUser(Map<String, User> user) {
        this.member = member;
    }

    public Map<String, Loan> getLoans() {
        return loans;
    }

    public void setLoans(Map<String, Loan> loans) {
        this.loans = loans;
    }

    public int getNextLoanNumber() {
        return nextLoanNumber;
    }

    public void setNextLoanNumber(int nextLoanNumber) {
        this.nextLoanNumber = nextLoanNumber;
    }

    public int activeLoanCountFor(String isbn) {
        int count = 0;
        for (Loan l : loans.values()) {
            if (l.getIsbn().equals(isbn) && l.getReturnDate() == null) {
                count++;
            }
        }
        return count;
    }

    public int activeLoansFor(String memberId, String isbn) {
        int count = 0;
        for (Loan l : loans.values()){
            if (l.getMemberID().equals(memberId) && l.getReturnDate() == null && l.getIsbn().equals(isbn)){
                count++;
            }
        }
        return count;
    }


    public void save(String path) {
        try (ObjectOutputStream out = new ObjectOutputStream((new FileOutputStream(path)))){
            out.writeObject(this);
        }catch (IOException e) {
            System.out.println("Warning: could not save data: " + e.getMessage());
        }
    }
    public  int activeLoansFor(String memberID){
        int count = 0;
        for (Loan l : loans.values()){
            if (l.getMemberID().equals(memberID) && l.getReturnDate() == null) {
                count++;
            }
        }
        return count;
    }

    public static Library load(String path) {
        File file = new File(path);
        if (!file.exists()) {
            return new Library();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (Library) in.readObject();
        }catch (IOException | ClassNotFoundException |ClassCastException e){
            System.out.println("Could not load saved data;" + e.getMessage());
            return new Library();
        }
    }
}
