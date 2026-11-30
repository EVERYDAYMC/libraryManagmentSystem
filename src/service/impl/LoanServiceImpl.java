package service.impl;

import model.Book;
import model.Loan;
import model.User;
import repository.BookRepository;
import repository.LoanRepository;
import repository.UserRepository;
import service.LoanService;

import java.time.LocalDate;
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
       User user = userRepository.findById(username).orElseThrow(() -> new IllegalArgumentException("User not found"));

       if (user.isBlocked()) {
           throw new IllegalStateException("Blocked users cannot borrow book");
       }

       long activeLoans = loanRepository.findAll().stream()
               .filter(l -> l.getUsername().equals(username) && l.isActive()).count();
       if (activeLoans >= MAX_ACTIVE_LOANS) {
           throw new IllegalStateException("Loan limit reached: max 5");
       }
       Book book = bookRepository.findById(isbn)
               .orElseThrow(() -> new IllegalArgumentException("Book not found"));

               book.borrowCopy();

               String id = "L" + nextLoanNumber();
        LocalDate today = LocalDate.now();
        Loan loan = new Loan(
                id,
                username,
                isbn,
                today,
                today.plusDays(LOAN_DAYS)
        );

        loanRepository.save(loan);
        bookRepository.save(book);
        return loan;
    }

    @Override
    public void returnBook(String loanId, String username, boolean admin) {
    Loan loan = loanRepository.findById(loanId)
            .orElseThrow(() -> new IllegalArgumentException("Loan record not found"));

        if (!admin &&!loan.getUsername().equals(username)) {
            throw new IllegalStateException("You can retutrn your own books");
        }
        if (!loan.isActive()) {
            throw new IllegalStateException("This loan has already been returned");
        }

        Book book = bookRepository.findById(loan.getIsbn())
                .orElseThrow(() -> new IllegalStateException("The book no longer exsists"));
        loan.markReturned();
        book.returnCopy();

        loanRepository.save(loan);
        bookRepository.save(book);

    }

    @Override
    public List<Loan> getAllLoans() {
        return loanRepository.findAll();
    }

    @Override
    public List<Loan> getLoansForUser(String username) {
        return loanRepository.findAll().stream().filter(l -> l.getUsername().equals(username)).toList();

    }

    private int nextLoanNumber() {
        return loanRepository.findAll().stream().mapToInt(l -> {
            try {
                return Integer.parseInt(l.getId().substring(1));
            }catch (Exception ignored){
                return 0;
            }
        })
                .max()
                .orElse(0) + 1;
    }
}
