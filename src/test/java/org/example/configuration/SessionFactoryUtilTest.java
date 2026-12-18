package org.example.configuration;

import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SessionFactoryUtilTest {

    @Test
    void environmentVariablesOverrideTheDatabaseSettings() {
        Configuration configuration = new Configuration();
        configuration.setProperty("hibernate.connection.url", "jdbc:mysql://localhost:3306/from_file");
        configuration.setProperty("hibernate.connection.username", "file_user");
        configuration.setProperty("hibernate.connection.password", "file_password");

        SessionFactoryUtil.applyEnvironment(configuration, Map.of(
                "TMS_DB_URL", "jdbc:mysql://db:3306/from_environment",
                "TMS_DB_PASSWORD", "secret",
                "PATH", "C:\\Windows"));

        assertEquals("jdbc:mysql://db:3306/from_environment", configuration.getProperty("hibernate.connection.url"));
        assertEquals("secret", configuration.getProperty("hibernate.connection.password"));
        // not set in the environment, so the value from the file stays
        assertEquals("file_user", configuration.getProperty("hibernate.connection.username"));
    }
}
