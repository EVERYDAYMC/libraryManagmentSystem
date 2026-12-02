package utils;

public class ConsoleFormatter {
    private ConsoleFormatter(){

    }

    public static void header(String title) {
        System.out.println();
        System.out.println("==========");
        System.out.println("  " + title);
        System.out.println("==========");
    }
    public static String clip(String value, int max) {
        if (value == null){
            return "";
        }
        return value.length() <= max ? value
                                : value.substring(0, max - 1) + "_";
    }
}
