import model.Book;
import model.Library;
import model.Loan;
import service.LibraryService;
import service.impl.LibraryServiceImpl;
import utils.GeneralUtil;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Scanner;

public class Main {

    public final LibraryService libraryService;

    public Main() {
        libraryService = new LibraryServiceImpl();
    }

    void main() {
        System.out.println("-----------------");
        System.out.println("Library Management System");
        System.out.println("-----------------");

        boolean running = true;

        while (running){
            GeneralUtil.getInstance().printMenu();
            int choice = GeneralUtil.getInstance().readInt("Choose an option: " ,0 ,10);
            switch (choice) {
                case 1 -> libraryService.addBook();
                case 2 -> libraryService.listBooks();
                case 3 -> libraryService.searchBooks();
                case 4 -> libraryService.updateBook();
                case 5 -> libraryService.removeBook();
                case 6 -> libraryService.registerMember();
                case 7 -> libraryService.listMembers();
                case 8 -> libraryService.borrowBook();
                case 9 -> libraryService.returnBook();
                case 10 -> libraryService.listLoans();
                case 0 -> running = false;
                default -> System.out.println("Invalid option");
            }
        }
    }
}