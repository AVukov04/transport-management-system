package org.example.menu;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConsoleInputTest {

    @Test
    void amountIsReadWithTwoDigitsAfterThePoint() {
        assertEquals(new BigDecimal("1250.50"), ConsoleInput.parseAmount("1250.5"));
        assertEquals(new BigDecimal("1250.50"), ConsoleInput.parseAmount("1250.500"));
        assertEquals(new BigDecimal("1000.00"), ConsoleInput.parseAmount("1e3"));
        assertEquals(new BigDecimal("-5.00"), ConsoleInput.parseAmount("-5"));
        assertEquals(new BigDecimal("0.00"), ConsoleInput.parseAmount("0e-999999999"));
        assertEquals(new BigDecimal("999999999999999.99"), ConsoleInput.parseAmount("999999999999999.99"));
    }

    @Test
    void amountWithTooManyDigitsIsRejected() {
        for (String text : List.of("1000000000000000", "0.001", "1e999999999", "1e2147483647", "1e-999999999",
                "-1e999999999", "", "abc")) {
            assertThrows(NumberFormatException.class, () -> ConsoleInput.parseAmount(text), text);
        }
    }
}
