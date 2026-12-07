package service.impl;

import model.DashboardStats;
import model.Loan;
import model.Role;
import model.User;
import repository.BookRepository;
import repository.LoanRepository;
import repository.UserRepository;
import service.UserService;
import utils.PasswordUtil;

import java.util.List;

public class UserServiceImpl implements UserService  {

    private final UserRepository userRepository;
    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;

    public UserServiceImpl(UserRepository userRepository, LoanRepository loanRepository, BookRepository bookRepository) {
        this.userRepository = userRepository;
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
    }

    @Override
    public User createUser(String username, String fullName, String email, String phone, String password, Role role) {
        validateRequired(username, "Username");
        validateRequired(fullName, "Full name");
        validateRequired(email, "Email");
        validateRequired(password, "Password");

        if (userRepository.findById(username).isPresent()) {
            throw new IllegalArgumentException(
                    "Password must contain at least 6 characters"
            );
        }

        User user = new User(
                username,
                fullName,
                email,
                phone == null ? "" : phone,
                PasswordUtil.hash(password),
                role
        );
        userRepository.save(user);
        return user;
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User getUser(String username) {
        return userRepository.findById(username).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    @Override
    public void updateUser(String username, String fullName, String email, String phone, Role role) {
    User user = getUser(username);
    user.setFullName(fullName);
    user.setEmail(email);
    user.setPhone(phone);
    user.setRole(role);

    userRepository.save(user);
    }

    @Override
    public void resetPassword(String username, String newPassword) {
    if (newPassword == null || newPassword.length() < 6) {
        throw new IllegalArgumentException(
                "Password must contain at least 6 characters"
        );
    }
    User user = getUser(username);
    user.setPasswordHash(PasswordUtil.hash(newPassword));
    userRepository.save(user);

    }

    @Override
    public void blockUser(String username) {
        User user = getUser(username);

        if ("admin".equals(username)){
            throw new IllegalStateException("The default admin cannot be blocked");
        }

        user.setBlocked(true);
        userRepository.save(user);
    }


    @Override
    public void unblockUser(String username) {
    User user = getUser(username);
    user.setBlocked(false);
    userRepository.save(user);
    }

    @Override
    public void deleteUser(String username) {
    User user = getUser(username);

    if("admin".equals(username)){
        throw new IllegalStateException("The default admin cannot be deleted");
    }
    if (activeBorrowed(username) > 0) {
        throw new IllegalStateException("Cannot delete user with active loans");
    }
    userRepository.deleteById(user.getUsername());
    }

    @Override
    public int totalBorrowed(String username) {
        return (int) loanRepository.findAll().stream().filter(l -> l.getUsername().equals(username)).count();
    }

    @Override
    public int totalReturned(String username) {
        return (int) loanRepository.findAll()
                .stream().filter(l -> l.getUsername().equals(username) && l.getReturnDate() != null ).count();
    }

    @Override
    public int activeBorrowed(String username) {
        return (int) loanRepository.findAll().stream().filter(l -> l.getUsername().equals(username) && l.isActive()).count();
    }

    @Override
    public DashboardStats getDashboardStats() {
        List<User> users = userRepository.findAll();
        List<Loan> loans = loanRepository.findAll();

        int activeUsers = (int) users.stream().filter(u -> !u.isBlocked()).count();
        int blockedUsers = (int) users.stream().filter(User::isBlocked).count();
        int adminUsers = (int) users.stream().filter(u -> u.getRole() == Role.ADMIN).count();
        int activeLoans = (int) loans.stream().filter(Loan::isActive).count();
        int returnLoans = (int) loans.stream().filter(Loan::isReturned).count();
        int totalBookTitles = bookRepository.findAll().size();
        int overdueLoans = (int) loans.stream().filter(Loan::isOverdue).count();

        int totalCopies = bookRepository.findAll().stream().mapToInt(b -> b.getTotalCopies()).sum();
        int availableCopies = bookRepository.findAll().stream().mapToInt(b -> b.getAvailableCopies()).sum();
        int borrowedCopies = totalCopies - availableCopies;

        return new DashboardStats(
                users.size(),
                activeUsers,
                blockedUsers,
                adminUsers,
                totalBookTitles,
                totalCopies,
                availableCopies,
                borrowedCopies,
                loans.size(),
                activeLoans,
                returnLoans,
                overdueLoans
        );

    }

    private void  validateRequired(String value, String field) {
        if (value == null || value.isBlank()){
            throw new IllegalArgumentException(
                    field + "Cannot be empty"
            );
        }
    }
}
