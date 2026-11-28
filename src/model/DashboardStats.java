package model;

public class DashboardStats {
    private int totalUsers;
    private int activeUsers;
    private int blockedUsers;
    private int adminUsers;
    private int totalBookTitles;
    private int totalCopies;
    private int availableCopies;
    private int borrowedCopies;
    private int totalLoans;
    private int activeLoans;
    private int returnedLoans;
    private int overdueLoans;

    public DashboardStats(int totalUsers, int activeUsers, int blockedUsers, int adminUsers, int totalBookTitles, int totalCopies, int availableCopies, int borrowedCopies, int totalLoans, int activeLoans, int returnedLoans, int overdueLoans) {
        this.totalUsers = totalUsers;
        this.activeUsers = activeUsers;
        this.blockedUsers = blockedUsers;
        this.adminUsers = adminUsers;
        this.totalBookTitles = totalBookTitles;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
        this.borrowedCopies = borrowedCopies;
        this.totalLoans = totalLoans;
        this.activeLoans = activeLoans;
        this.returnedLoans = returnedLoans;
        this.overdueLoans = overdueLoans;
    }

    public int getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(int totalUsers) {
        this.totalUsers = totalUsers;
    }

    public int getActiveUsers() {
        return activeUsers;
    }

    public void setActiveUsers(int activeUsers) {
        this.activeUsers = activeUsers;
    }

    public int getBlockedUsers() {
        return blockedUsers;
    }

    public void setBlockedUsers(int blockedUsers) {
        this.blockedUsers = blockedUsers;
    }

    public int getAdminUsers() {
        return adminUsers;
    }

    public void setAdminUsers(int adminUsers) {
        this.adminUsers = adminUsers;
    }

    public int getTotalBookTitles() {
        return totalBookTitles;
    }

    public void setTotalBookTitles(int totalBookTitles) {
        this.totalBookTitles = totalBookTitles;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(int totalCopies) {
        this.totalCopies = totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
    }

    public int getBorrowedCopies() {
        return borrowedCopies;
    }

    public void setBorrowedCopies(int borrowedCopies) {
        this.borrowedCopies = borrowedCopies;
    }

    public int getTotalLoans() {
        return totalLoans;
    }

    public void setTotalLoans(int totalLoans) {
        this.totalLoans = totalLoans;
    }

    public int getActiveLoans() {
        return activeLoans;
    }

    public void setActiveLoans(int activeLoans) {
        this.activeLoans = activeLoans;
    }

    public int getReturnedLoans() {
        return returnedLoans;
    }

    public void setReturnedLoans(int returnedLoans) {
        this.returnedLoans = returnedLoans;
    }

    public int getOverdueLoans() {
        return overdueLoans;
    }

    public void setOverdueLoans(int overdueLoans) {
        this.overdueLoans = overdueLoans;
    }

    public  double getCollectionUsagePercent() {
        return totalCopies == 0 ? 0 : borrowedCopies * 100.0 / totalCopies;
    }
}
