package service.impl;

import model.Book;
import repository.BookRepository;
import repository.LoanRepository;
import service.BookService;

import java.util.List;
import java.util.Locale;

public class BookServiceImpl implements BookService {
    public BookServiceImpl(BookRepository bookRepository, LoanRepository loanRepository) {
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
    }

    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;
    @Override
    public Book addBook(String isbn, String title, String author, String category, int copies) {
        if (bookRepository.findById(isbn).isPresent()){
            throw new IllegalArgumentException("A book with this ISBN already exists");
        }
        if (copies < 1) {
            throw new IllegalArgumentException("Copies must be greter than zero");
        }

        Book book = new Book(isbn, title, author, category, copies);

        bookRepository.save(book);
        return book;
    }

    @Override
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    @Override
    public List<Book> search(String query) {
       String q = query.toLowerCase();

       return bookRepository.findAll().stream().filter(b ->
       b.getIsbn().toLowerCase().contains(q)||
       b.getTitle().toLowerCase().contains(q)||
       b.getAuthor().toLowerCase().contains(q)||
       b.getCategory().toLowerCase().contains(q)
       ).toList();
    }

    @Override
    public Book getBook(String isbn) {
        return bookRepository.findById(isbn)
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));
    }

    @Override
    public void updateBook(String isbn, String title, String author, String category, int totalCopies) {
        Book book = getBook(isbn);

        int activeLoans = (int) loanRepository.findAll().stream()
                .filter(l -> l.getIsbn().equals(isbn) && l.isActive()).count();
        if (totalCopies < activeLoans){
            throw new IllegalArgumentException("Total copies cannot be less than active loans");
        }

    book.setTitle(title);
    book.setAuthor(author);
    book.setCategory(category);
    book.setTotalCopies(totalCopies);
    book.recalculateAvailableCopies(activeLoans);

    bookRepository.save(book);
    }

    @Override
    public void deleteBook(String isbn) {
    Book book = getBook(isbn);
    boolean activeLoan = loanRepository.findAll().stream()
            .anyMatch(l -> l.getIsbn().equals(isbn) && l.isActive());
    if (activeLoan){
        throw new IllegalStateException(
                "Cannot delete a book with active loan"
        );
    }

    bookRepository.deleteById(book.getIsbn());
    }
}
