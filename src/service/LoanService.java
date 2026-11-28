package service;

import model.Loan;

import java.util.List;

public interface LoanService {
    Loan borrowBook(String username, String isbn);

    void returnBook(String loanId, String username, boolean admin);

    List<Loan> getAllLoans();

    List<Loan> getLoansForUser(String username);
}
