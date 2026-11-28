package service;

import model.User;

public interface AuthService{
    User login (String username, String password);

    void changePassword(User user, String currentPassword, String newPassword);
}
