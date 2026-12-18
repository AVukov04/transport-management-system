package org.example.menu;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Scanner;

public class ConsoleInput {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final int MAX_AMOUNT_DIGITS = 15;

    // the input ended (Ctrl+D, or Ctrl+Z on Windows) before Exit was chosen
    public static class InputEndedException extends RuntimeException {
    }

    public static String readString(String prompt) {
        System.out.print(prompt + ": ");
        if (!SCANNER.hasNextLine()) {
            throw new InputEndedException();
        }
        return SCANNER.nextLine().trim();
    }

    public static long readLong(String prompt) {
        while (true) {
            try {
                return Long.parseLong(readString(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number!");
            }
        }
    }

    public static int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readString(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number!");
            }
        }
    }

    public static BigDecimal readBigDecimal(String prompt) {
        while (true) {
            try {
                return parseAmount(readString(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number, e.g. 1250.50, with up to " + MAX_AMOUNT_DIGITS
                        + " digits before and 2 after the decimal point!");
            }
        }
    }

    // 1e999999999 is a valid BigDecimal, but the MySQL driver writes out all its zeros and the memory ends
    static BigDecimal parseAmount(String text) {
        BigDecimal amount = new BigDecimal(text).stripTrailingZeros();
        long digitsBeforePoint = (long) amount.precision() - amount.scale();
        if (amount.scale() > 2 || digitsBeforePoint > MAX_AMOUNT_DIGITS) {
            throw new NumberFormatException("Too many digits");
        }
        return amount.setScale(2);
    }

    public static Double readOptionalDouble(String prompt) {
        while (true) {
            String text = readString(prompt + " (empty for none)");
            if (text.isEmpty()) {
                return null;
            }
            try {
                double value = Double.parseDouble(text);
                // "NaN", "Infinity" and 1e999 are parsed too, but are not real weights
                if (Double.isFinite(value)) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // the message below is shown
            }
            System.out.println("Please enter a number, e.g. 1250.5!");
        }
    }

    public static Integer readOptionalInt(String prompt) {
        while (true) {
            String text = readString(prompt + " (empty for none)");
            if (text.isEmpty()) {
                return null;
            }
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number!");
            }
        }
    }

    public static LocalDate readDate(String prompt) {
        while (true) {
            try {
                return LocalDate.parse(readString(prompt + " (yyyy-MM-dd)"));
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date! Use the format yyyy-MM-dd, e.g. 2026-11-20.");
            }
        }
    }

    public static boolean readYesNo(String prompt) {
        while (true) {
            String text = readString(prompt + " (y/n)").toLowerCase(Locale.ROOT);
            if (text.equals("y") || text.equals("yes")) {
                return true;
            }
            if (text.equals("n") || text.equals("no")) {
                return false;
            }
            System.out.println("Please answer y or n!");
        }
    }

    public static <E extends Enum<E>> E readEnum(String prompt, Class<E> type) {
        StringBuilder options = new StringBuilder();
        for (E constant : type.getEnumConstants()) {
            options.append(options.length() == 0 ? "" : ", ").append(constant.name());
        }
        while (true) {
            String text = readString(prompt + " [" + options + "]").toUpperCase(Locale.ROOT);
            try {
                return Enum.valueOf(type, text);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid value!");
            }
        }
    }
}
