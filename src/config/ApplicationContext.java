package config;

import model.Loan;
import model.Role;
import repository.BookRepository;
import repository.LoanRepository;
import repository.UserRepository;
import repository.impl.FileBookRepository;
import repository.impl.FileLoanRepository;
import repository.impl.FileUserRepository;
import service.AuthService;
import service.BookService;
import service.LoanService;
import service.UserService;
import service.impl.AuthServiceImpl;
import service.impl.BookServiceImpl;
import service.impl.LoanServiceImpl;
import service.impl.UserServiceImpl;

import java.nio.file.Path;

public class ApplicationContext {
    private static final Path DATA_DIR = Path.of("data");

    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;

    private final AuthService authService;
    private final UserService userService;
    private final BookService bookService;
    private final LoanService loanService;

    public ApplicationContext() {
        this.userRepository = new FileUserRepository(DATA_DIR.resolve("user.dat"));
        this.bookRepository = new FileBookRepository(DATA_DIR.resolve("books.dat"));
        this.loanRepository = new FileLoanRepository(DATA_DIR.resolve("loans.dat"));

        this.authService = new AuthServiceImpl(userRepository);
        this.userService = new UserServiceImpl(userRepository,loanRepository,bookRepository);
        this.bookService = new BookServiceImpl(bookRepository,loanRepository);
        this.loanService = new LoanServiceImpl(userRepository,bookRepository,loanRepository);

        initializeDefaultAdmin();
    }
    private void initializeDefaultAdmin() {
        if (userRepository.findAll().isEmpty()) {
            userService.createUser(
                    "admin",
                    "System administrator",
                    "admin@library.local",
                    "",
                    "Admin123!",
                    Role.ADMIN
            );
        }
    }

    public AuthService getAuthService() {
        return authService;
    }

    public UserService getUserService() {
        return userService;
    }

    public BookService getBookService() {
        return bookService;
    }

    public LoanService getLoanService() {
        return loanService;
    }
}
