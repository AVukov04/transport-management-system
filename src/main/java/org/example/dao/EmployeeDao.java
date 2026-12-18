package org.example.dao;

import org.example.configuration.SessionFactoryUtil;
import org.example.dto.DriverStatsDto;
import org.example.entity.Employee;
import org.example.enums.Qualification;
import org.example.enums.Role;
import org.hibernate.LockMode;
import org.hibernate.Session;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;

public class EmployeeDao {

    public static void createEmployee(Employee employee) {
        SessionFactoryUtil.getSessionFactory().inTransaction(session -> session.persist(employee));
    }

    public static List<Employee> getEmployees() {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery("SELECT e FROM Employee e", Employee.class)
                    .getResultList();
        }
    }

    public static Employee getEmployee(long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.find(Employee.class, id);
        }
    }

    public static Employee getEmployee(Session session, long id) {
        return session.find(Employee.class, id);
    }

    // other transactions that lock the same row wait until this one ends
    // only the id is selected, so nothing else is locked or read too early
    public static void lockEmployee(Session session, long id) {
        session.createQuery("SELECT e.id FROM Employee e WHERE e.id = :id", Long.class)
                .setParameter("id", id)
                .setHibernateLockMode(LockMode.PESSIMISTIC_WRITE)
                .getSingleResultOrNull();
    }

    public static void updateEmployee(Session session, long id, Employee employee) {
        Employee existing = session.find(Employee.class, id);
        existing.setFirstName(employee.getFirstName());
        existing.setLastName(employee.getLastName());
        existing.setPhoneNumber(employee.getPhoneNumber());
        existing.setEmail(employee.getEmail());
        existing.setSalary(employee.getSalary());
        existing.setRole(employee.getRole());
        existing.setQualifications(new HashSet<>(employee.getQualifications()));
    }

    public static void deleteEmployee(long id) {
        SessionFactoryUtil.getSessionFactory().inTransaction(session -> {
            Employee employee = session.find(Employee.class, id);
            session.remove(employee);
        });
    }

    public static boolean hasTransports(long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery(
                            "SELECT COUNT(t) FROM Transport t WHERE t.driver.id = :id", Long.class)
                    .setParameter("id", id).getSingleResult();
            return count > 0;
        }
    }

    public static List<Employee> getEmployeesSortedBySalary(boolean ascending) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            String order = ascending ? "ASC" : "DESC";
            return session.createQuery(
                            "SELECT e FROM Employee e ORDER BY e.salary " + order + ", e.lastName, e.firstName",
                            Employee.class)
                    .getResultList();
        }
    }

    public static List<Employee> getEmployeesSortedByQualificationCount(boolean ascending) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            String order = ascending ? "ASC" : "DESC";
            return session.createQuery(
                            "SELECT e FROM Employee e ORDER BY SIZE(e.qualifications) " + order +
                                    ", e.salary DESC", Employee.class)
                    .getResultList();
        }
    }

    public static List<Employee> getEmployeesByQualification(Qualification qualification) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT e FROM Employee e WHERE :qualification MEMBER OF e.qualifications",
                            Employee.class)
                    .setParameter("qualification", qualification)
                    .getResultList();
        }
    }

    public static List<Employee> getEmployeesBySalaryBetween(BigDecimal min, BigDecimal max) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT e FROM Employee e WHERE e.salary BETWEEN :min AND :max " +
                                    "ORDER BY e.salary, e.lastName, e.firstName",
                            Employee.class)
                    .setParameter("min", min)
                    .setParameter("max", max)
                    .getResultList();
        }
    }

    public static List<Employee> getDrivers() {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery("SELECT e FROM Employee e WHERE e.role = :role", Employee.class)
                    .setParameter("role", Role.DRIVER)
                    .getResultList();
        }
    }

    // also former drivers with completed transports, so the sum is the same as the total revenue
    public static List<DriverStatsDto> getDriverStats(LocalDate today) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT new org.example.dto.DriverStatsDto(e.id, e.firstName, e.lastName, COUNT(t), SUM(t.price)) " +
                                    "FROM Employee e LEFT JOIN e.transports t ON t.arrivalDate <= :today " +
                                    "WHERE e.role = :role OR t IS NOT NULL " +
                                    "GROUP BY e.id, e.firstName, e.lastName " +
                                    "ORDER BY COALESCE(SUM(t.price), 0) DESC, e.id",
                            DriverStatsDto.class)
                    .setParameter("today", today)
                    .setParameter("role", Role.DRIVER)
                    .getResultList();
        }
    }
}
