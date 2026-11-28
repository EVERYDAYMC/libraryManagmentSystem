package service;

import model.Book;

import java.util.List;

public interface BookService {
    Book addBook(String isbn, String title, String author, String category, int copies);

    List<Book> getAllBooks();

    List<Book> search(String query);

    Book getBook(String isbn);

    void updateBook(String isbn,String title, String author, String category, int totalCopies);

    void deleteBook(String isbn);
}


