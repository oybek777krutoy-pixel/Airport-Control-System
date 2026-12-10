import java.util.Scanner;
import java.util.Locale;

/** Reads and checks user input so a wrong value does not stop the program. */
public class InputHelper {
    private Scanner scanner;

    public InputHelper(Scanner scanner) {
        this.scanner = scanner;
    }

    public int readInt(String message, int min, int max) {
        while (true) {
            System.out.print(message);
            String line = scanner.nextLine().trim();

            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Please enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("That is not a valid whole number. Try again.");
            }
        }
    }

    public double readPositiveDouble(String message) {
        while (true) {
            System.out.print(message);
            String line = scanner.nextLine().trim();

            try {
                double value = Double.parseDouble(line);
                if (value > 0 && Double.isFinite(value)) {
                    return value;
                }
                System.out.println("Please enter a number greater than zero.");
            } catch (NumberFormatException e) {
                System.out.println("That is not a valid number. Try again.");
            }
        }
    }

    public String readText(String message) {
        while (true) {
            System.out.print(message);
            String value = scanner.nextLine().trim();

            if (value.isEmpty()) {
                System.out.println("This field cannot be empty.");
            } else if (value.contains("|") || value.contains("\n") || value.contains("\r")) {
                System.out.println("Please do not use the | symbol or line breaks.");
            } else {
                return value;
            }
        }
    }

    public String readOption(String message, String[] options) {
        while (true) {
            System.out.print(message);
            String value = scanner.nextLine().trim().toUpperCase(Locale.ROOT);

            for (String option : options) {
                if (option.equals(value)) {
                    return value;
                }
            }

            System.out.print("Choose one of these values: ");
            for (int i = 0; i < options.length; i++) {
                System.out.print(options[i]);
                if (i < options.length - 1) {
                    System.out.print(", ");
                }
            }
            System.out.println();
        }
    }
}
