package repository.impl;

import model.Book;
import repository.BookRepository;

import java.nio.file.Path;

public class FileBookRepository extends  AbstractFileRepository<Book, String> implements BookRepository  {

    public FileBookRepository(Path file) {
        super(file);
    }

    @Override
    protected String getId(Book entity) {
        return entity.getIsbn();
    }
}
