package org.example;

import org.example.configuration.SessionFactoryUtil;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.function.Executable;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public abstract class DatabaseTest {

    private static final String MYSQL_TEST_DATABASE = "jdbc:mysql://[^/]+/tms_test(\\?.*)?";

    // runs before the SessionFactory is created, so the real database is never touched
    @BeforeAll
    static void checkThatTheDatabaseIsForTests() {
        String url = SessionFactoryUtil.createConfiguration().getProperty("hibernate.connection.url");
        if (url == null || !(url.startsWith("jdbc:h2:mem:") || url.matches(MYSQL_TEST_DATABASE))) {
            throw new IllegalStateException("The tests run only with an H2 in-memory database or MySQL named tms_test! "
                    + "Unset TMS_DB_URL, check TMS_TEST_DB_URL, and fix or delete src/test/resources/hibernate.properties.");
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
