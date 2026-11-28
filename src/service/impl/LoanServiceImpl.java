package service.impl;

import model.Loan;
import repository.BookRepository;
import repository.LoanRepository;
import repository.UserRepository;
import service.LoanService;

import java.util.List;

public class LoanServiceImpl implements LoanService {
    private static final int MAX_ACTIVE_LOANS = 5;
    private static final int LOAN_DAYS = 14;

    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    public LoanServiceImpl(UserRepository userRepository, BookRepository bookRepository, LoanRepository loanRepository) {
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
    }

    private final LoanRepository loanRepository;

    @Override
    public Loan borrowBook(String username, String isbn) {
        return null;
    }

    @Override
    public void returnBook(String loanId, String username, boolean admin) {

    }

    @Override
    public List<Loan> getAllLoans() {
        return List.of();
    }

    @Override
    public List<Loan> getLoansForUser(String username) {
        return List.of();
    }
}
