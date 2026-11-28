package repository.impl;

import model.Loan;
import repository.LoanRepository;

import java.nio.file.Path;

public class FileLoanRepository extends AbstractFileRepository<Loan, String> implements LoanRepository {

    public FileLoanRepository(Path file){
        super(file);
    }

    @Override
    protected String getId(Loan entity) {
        return entity.getId();
    }
}
