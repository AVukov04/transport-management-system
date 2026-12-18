package org.example.configuration;

import org.example.entity.*;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.hibernate.service.ServiceRegistry;

import java.util.Map;

public class SessionFactoryUtil {

    // these environment variables override the values in hibernate.properties
    private static final Map<String, String> ENVIRONMENT_SETTINGS = Map.of(
            "TMS_DB_URL", "hibernate.connection.url",
            "TMS_DB_USER", "hibernate.connection.username",
            "TMS_DB_PASSWORD", "hibernate.connection.password");

    private static SessionFactory sessionFactory;

    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            Configuration configuration = createConfiguration();
            configuration.addAnnotatedClass(Company.class);
            configuration.addAnnotatedClass(Person.class);
            configuration.addAnnotatedClass(Employee.class);
            configuration.addAnnotatedClass(Client.class);
            configuration.addAnnotatedClass(Vehicle.class);
            configuration.addAnnotatedClass(Transport.class);
            ServiceRegistry serviceRegistry
                    = new StandardServiceRegistryBuilder()
                    .applySettings(configuration.getProperties()).build();
            sessionFactory = configuration.buildSessionFactory(serviceRegistry);
        }
        return sessionFactory;
    }

    public static synchronized void close() {
        if (sessionFactory != null) {
            sessionFactory.close();
            sessionFactory = null;
        }
    }

    public static Configuration createConfiguration() {
        Configuration configuration = new Configuration();
        applyEnvironment(configuration, System.getenv());
        return configuration;
    }

    static void applyEnvironment(Configuration configuration, Map<String, String> environment) {
        ENVIRONMENT_SETTINGS.forEach((variable, property) -> {
            String value = environment.get(variable);
            if (value != null) {
                configuration.setProperty(property, value);
            }
        });
    }
}
