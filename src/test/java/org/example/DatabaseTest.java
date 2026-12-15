package org.example;

import org.example.configuration.SessionFactoryUtil;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.function.Executable;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public abstract class DatabaseTest {

    // runs before the SessionFactory is created, so the real database is never touched
    @BeforeAll
    static void checkThatTheDatabaseIsForTests() {
        String url = new Configuration().getProperty("hibernate.connection.url");
        if (url == null || !url.startsWith("jdbc:h2:mem:")) {
            throw new IllegalStateException("The tests run only with an H2 in-memory database! "
                    + "Copy src/test/resources/hibernate.properties.template to hibernate.properties in the same folder.");
        }
    }

    @BeforeEach
    void clearDatabase() {
        SessionFactoryUtil.getSessionFactory().getSchemaManager().truncate();
    }

    protected static void assertRejected(String expectedMessage, Executable action) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, action);
        assertEquals(expectedMessage, exception.getMessage());
    }

    protected static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), "expected " + expected + " but was " + actual);
    }
}
