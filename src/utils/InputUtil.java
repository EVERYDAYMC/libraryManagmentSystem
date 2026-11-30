package utils;

import java.util.Scanner;

public class InputUtil {
    private final Scanner scanner;

    public InputUtil(Scanner scanner){
        this.scanner = scanner;
    }
    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public String readRequired(String prompt) {
        while(true){
            String value = readLine((prompt));

            if (!value.isBlank()){
                return value;
            }
            System.out.println("This field cannot be empty");
        }
    }
    public int readInt(String prompt, int min, int max) {
        while(true){
            try {
                int value = Integer.parseInt(readLine(prompt));

                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {

            }
            System.out.printf("Enter a number from %d to %d.%n",min, max);
        }
    }
    public boolean confirm(String prompt) {
        return readLine(prompt).equalsIgnoreCase("y");
    }
    public void pause() {
        readLine("\n Press Enter to continue...");
    }
}


