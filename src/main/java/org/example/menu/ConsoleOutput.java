package org.example.menu;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.function.Function;

public class ConsoleOutput {

    public static <T> void printAll(Collection<T> items, Function<T, String> format) {
        if (items.isEmpty()) {
            System.out.println("No records.");
        }
        items.forEach(item -> System.out.println(format.apply(item)));
    }

    // every sum with two decimals, also a zero that does not come from the database
    public static String money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
