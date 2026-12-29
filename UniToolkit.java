import java.security.SecureRandom;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

public class UniToolkit {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Map<String, Double> GRADE_POINTS = new LinkedHashMap<>();

    static {
        GRADE_POINTS.put("AA", 4.0);
        GRADE_POINTS.put("BA", 3.5);
        GRADE_POINTS.put("BB", 3.0);
        GRADE_POINTS.put("CB", 2.5);
        GRADE_POINTS.put("CC", 2.0);
        GRADE_POINTS.put("DC", 1.5);
        GRADE_POINTS.put("DD", 1.0);
        GRADE_POINTS.put("FD", 0.5);
        GRADE_POINTS.put("FF", 0.0);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("=========================================");
        System.out.println("          Java Uni Toolkit CLI           ");
        System.out.println("=========================================");

        while (running) {
            printMenu();
            System.out.print("Select an option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    calculatePassingScore(scanner);
                    break;
                case "2":
                    calculateGpa(scanner);
                    break;
                case "3":
                    generatePassword(scanner);
                    break;
                case "4":
                    convertNumberBase(scanner);
                    break;
                case "0":
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("[!] Invalid option. Please enter 0-4.");
            }
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1. Minimum Final Score Calculator");
        System.out.println("2. GPA Calculator (4.00 Scale)");
        System.out.println("3. Secure Password Generator");
        System.out.println("4. Number Base Converter (BIN/OCT/DEC/HEX)");
        System.out.println("0. Exit");
    }

    private static void calculatePassingScore(Scanner scanner) {
        System.out.println("\n--- Minimum Final Score Calculator ---");
        double midterm = readDouble(scanner, "Midterm score (0-100): ", 0, 100);
        double midtermWeight = readDouble(scanner, "Midterm weight % (1-99): ", 1, 99);
        double target = readDouble(scanner, "Target passing grade (0-100): ", 0, 100);

        double finalWeight = 100.0 - midtermWeight;
        double requiredFinal = (target - (midterm * (midtermWeight / 100.0))) / (finalWeight / 100.0);

        if (requiredFinal <= 0) {
            System.out.printf(Locale.US, "Result: You have already reached %.2f mathematically (0.00 needed on final).%n", target);
        } else if (requiredFinal > 100) {
            System.out.printf(Locale.US, "Result: Required final score is %.2f (above 100 - not achievable without extra credit).%n", requiredFinal);
        } else {
            System.out.printf(Locale.US, "Result: You need at least %.2f on the final exam (weight: %.0f%%).%n", requiredFinal, finalWeight);
        }
    }

    private static void calculateGpa(Scanner scanner) {
        System.out.println("\n--- GPA Calculator (4.00 Scale) ---");
        System.out.println("Accepted letter grades: " + String.join(", ", GRADE_POINTS.keySet()));
        int count = readInt(scanner, "Number of courses (1-20): ", 1, 20);

        double totalWeighted = 0.0;
        double totalCredits = 0.0;

        for (int i = 1; i <= count; i++) {
            System.out.println("\nCourse #" + i);
            double credits = readDouble(scanner, "  Credits (0.5-15): ", 0.5, 15.0);
            String grade = readGrade(scanner, "  Letter grade: ");

            totalWeighted += credits * GRADE_POINTS.get(grade);
            totalCredits += credits;
        }

        double gpa = totalWeighted / totalCredits;
        System.out.printf(Locale.US, "%nTotal Credits: %.1f | Semester GPA: %.2f / 4.00%n", totalCredits, gpa);
    }

    private static void generatePassword(Scanner scanner) {
        System.out.println("\n--- Secure Password Generator ---");
        int length = readInt(scanner, "Password length (6-64): ", 6, 64);
        boolean useUpper = readYesNo(scanner, "Include uppercase letters? (y/n): ");
        boolean useDigits = readYesNo(scanner, "Include digits? (y/n): ");
        boolean useSymbols = readYesNo(scanner, "Include symbols? (y/n): ");

        String lower = "abcdefghijklmnopqrstuvwxyz";
        String upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String digits = "0123456789";
        String symbols = "!@#$%^&*()-_=+[]{}?";

        StringBuilder pool = new StringBuilder(lower);
        StringBuilder password = new StringBuilder();
        password.append(lower.charAt(RANDOM.nextInt(lower.length())));

        if (useUpper) {
            pool.append(upper);
            password.append(upper.charAt(RANDOM.nextInt(upper.length())));
        }
        if (useDigits) {
            pool.append(digits);
            password.append(digits.charAt(RANDOM.nextInt(digits.length())));
        }
        if (useSymbols) {
            pool.append(symbols);
            password.append(symbols.charAt(RANDOM.nextInt(symbols.length())));
        }

        while (password.length() < length) {
            password.append(pool.charAt(RANDOM.nextInt(pool.length())));
        }

        char[] chars = password.toString().toCharArray();
        for (int i = chars.length - 1; i > 0; i--) {
            int j = RANDOM.nextInt(i + 1);
            char temp = chars[i];
            chars[i] = chars[j];
            chars[j] = temp;
        }

        System.out.println("Generated Password: " + new String(chars));
    }

    private static void convertNumberBase(Scanner scanner) {
        System.out.println("\n--- Number Base Converter ---");
        int fromBase = readBase(scanner, "Source base (2, 8, 10, 16): ");
        System.out.print("Enter integer value: ");
        String raw = scanner.nextLine().trim();

        try {
            long value = Long.parseLong(raw, fromBase);
            System.out.println("Binary (2)     : " + Long.toString(value, 2));
            System.out.println("Octal (8)      : " + Long.toString(value, 8));
            System.out.println("Decimal (10)   : " + value);
            System.out.println("Hex (16)       : " + Long.toString(value, 16).toUpperCase(Locale.ROOT));
        } catch (NumberFormatException e) {
            System.out.println("[!] '" + raw + "' is not a valid base-" + fromBase + " integer (or overflows 64-bit long).");
        }
    }

    private static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.printf("Please enter an integer between %d and %d.%n", min, max);
        }
    }

    private static double readDouble(Scanner scanner, String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().replace(',', '.');
            try {
                double value = Double.parseDouble(input);
                if (!Double.isNaN(value) && value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.printf(Locale.US, "Please enter a number between %.1f and %.1f.%n", min, max);
        }
    }

    private static String readGrade(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String grade = scanner.nextLine().trim().toUpperCase(Locale.ROOT);
            if (GRADE_POINTS.containsKey(grade)) {
                return grade;
            }
            System.out.println("Invalid grade. Use one of: " + String.join(", ", GRADE_POINTS.keySet()));
        }
    }

    private static boolean readYesNo(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String answer = scanner.nextLine().trim().toLowerCase(Locale.ROOT);
            if (answer.equals("y") || answer.equals("yes")) {
                return true;
            }
            if (answer.equals("n") || answer.equals("no")) {
                return false;
            }
            System.out.println("Please enter 'y' or 'n'.");
        }
    }

    private static int readBase(Scanner scanner, String prompt) {
        while (true) {
            int base = readInt(scanner, prompt, 2, 16);
            if (base == 2 || base == 8 || base == 10 || base == 16) {
                return base;
            }
            System.out.println("Supported bases are 2, 8, 10, and 16.");
        }
    }
}
