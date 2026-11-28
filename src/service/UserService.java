package service;

import model.DashboardStats;
import model.Role;
import model.User;

import java.util.List;

public interface UserService {
    User createUser(String username, String fullName, String email, String phone, String password, Role role);

    List<User> getAllUsers();

    User getUser(String username);

    void updateUser(String username, String fullName, String email, String phone,Role role);

    void resetPassword(String username, String newPassword);

    void blockUser(String username);

    void unblockUser(String username);

    void deleteUser(String username);

    int totalBorrowed(String username);

    int totalReturned(String username);

    int activeBorrowed(String username);

    DashboardStats getDashboardStats();
}
