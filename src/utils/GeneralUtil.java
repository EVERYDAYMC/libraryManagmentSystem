package utils;

import model.Book;
import model.Library;

import java.util.Scanner;


public class GeneralUtil {

    private static final Scanner IN = new Scanner(System.in);
    private static final GeneralUtil INSTANCE = new GeneralUtil();

    private  GeneralUtil(){

    }

    public static GeneralUtil getInstance(){
        return INSTANCE;
    }

    public boolean confirm(String prompt) {
        return readLine(prompt).equalsIgnoreCase("y");
    }

    public int readInt(String prompt, int min,int max, boolean allowBlank) {
        while (true){
            String s =readLine(prompt);
            if (allowBlank && s.isBlank()) {
                return  Integer.MIN_VALUE;
            }
            try {
                int n = Integer.parseInt(s);

                if (n >= min && n <= max) {
                    return n;
                }
            }catch (NumberFormatException ignored) {
                System.out.printf("Enter whole number from %d to %d, or press Enter to keep.%n", min, max);
            }
        }
    }

    public String clip(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max - 1) + "...";
    }

    public String readNonEmpty(String prompt) {
        while (true) {
            String s = readLine(prompt).trim();
            if (!s.isEmpty()) {
                return s;
            }
            System.out.println("This field cannot be Empty");
        }
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return IN.nextLine().trim();
    }


    public int readInt (String prompt, int min, int max) {
        while(true) {
            try {
                int n = Integer.parseInt(readLine(prompt));
                if (n >= min && n <= max) {
                    return n;
                }
            } catch (NumberFormatException ignored) {
                System.out.printf("Enter a whole number from %d to %d.%n",min ,max);
            }
        }
    }
    public void printMenu (){
        System.out.println("---- Main Menu ----");
        System.out.println("1. Add books");
        System.out.println("2. List all books");
        System.out.println("3. Search books");
        System.out.println("4. Update books");
        System.out.println("5. Delete books");

        System.out.println("6. Register Member");
        System.out.println("7. List Members");
        System.out.println("8. Borrow book");
        System.out.println("9. Return book");
        System.out.println("10. View loan Records");
        System.out.println("0. Save and exit");
        System.out.println("---------------");
    }
}
