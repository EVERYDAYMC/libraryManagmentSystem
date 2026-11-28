package service.impl;

import model.User;
import repository.UserRepository;
import service.AuthService;
import utils.PasswordUtil;

import java.time.LocalDate;

public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;

    public AuthServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User login(String username, String password) {
        User user = userRepository.findById(username).orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));
        if (user.isBlocked()){
            throw new IllegalStateException("Your account is blocked");
        }

        if (!PasswordUtil.verify(password, user.getPasswordHash())){
            throw  new IllegalArgumentException("Invalid username or password");
        }
        user.setLastLogin(LocalDate.now());
        userRepository.save(user);

        return user;
    }


    @Override
    public void changePassword(User user, String currentPassword, String newPassword) {
    if (!PasswordUtil.verify(currentPassword, user.getPasswordHash())){
        throw new IllegalArgumentException("Current password is incorrect");
    }
    validatePassword(newPassword);

    user.setPasswordHash(PasswordUtil.hash(newPassword));
    userRepository.save(user);
    }
    private void validatePassword(String password){
        if (password == null || password.length() <6){
            throw new IllegalArgumentException("Password must contain at");
        }
    }
}
