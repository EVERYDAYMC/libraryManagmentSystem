package repository.impl;

import model.User;
import repository.UserRepository;

import java.nio.file.Path;

public class FileUserRepository extends AbstractFileRepository<User, String> implements UserRepository {

   public FileUserRepository (Path file) {
       super(file);
   }

    @Override
    protected String getId(User entity) {
        return entity.getUsername();
    }
}
