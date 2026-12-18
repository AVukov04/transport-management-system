package org.example.service;

import org.example.configuration.SessionFactoryUtil;
import org.example.dao.EmployeeDao;
import org.example.dao.TransportDao;
import org.example.entity.Company;
import org.example.entity.Employee;
import org.example.entity.Transport;
import org.example.enums.Qualification;
import org.example.enums.Role;
import org.example.validator.TransportValidator;
import org.example.validator.ValidationUtil;
import org.hibernate.Session;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class EmployeeService {

    public static void createEmployee(Employee employee, long companyId) {
        Company company = CompanyService.getCompany(companyId);
        employee.setCompany(company);
        validateEmployee(employee);
        EmployeeDao.createEmployee(employee);
    }

    public static List<Employee> getEmployees() {
        return EmployeeDao.getEmployees();
    }

    public static Employee getEmployee(long id) {
        return checkFound(EmployeeDao.getEmployee(id), id);
    }

    static Employee getEmployee(Session session, long id) {
        return checkFound(EmployeeDao.getEmployee(session, id), id);
    }

    private static Employee checkFound(Employee employee, long id) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee with id " + id + " does not exist!");
        }
        return employee;
    }

    public static void updateEmployee(long id, Employee employee) {
        SessionFactoryUtil.getSessionFactory().inTransaction(session -> {
            // no new transport can be given to the driver between the check and the update
            EmployeeDao.lockEmployee(session, id);
            Employee existing = getEmployee(session, id);
            employee.setCompany(existing.getCompany());
            validateEmployee(employee);
            checkUpcomingTransports(session, id, employee);
            EmployeeDao.updateEmployee(session, id, employee);
        });
    }

    public static void deleteEmployee(long id) {
        getEmployee(id);
        if (EmployeeDao.hasTransports(id)) {
            throw new IllegalArgumentException("The employee is a driver of existing transports. Delete them first!");
        }
        EmployeeDao.deleteEmployee(id);
    }

    private static void checkUpcomingTransports(Session session, long id, Employee employee) {
        List<Transport> upcoming = TransportDao.getUpcomingTransportsOfDriver(session, id, LocalDate.now());
        if (employee.getRole() != Role.DRIVER && !upcoming.isEmpty()) {
            throw new IllegalArgumentException("The employee is a driver of upcoming transports, the role cannot be changed!");
        }
        for (Transport transport : upcoming) {
            Qualification required = TransportValidator.getRequiredQualification(transport);
            if (required != null && !employee.getQualifications().contains(required)) {
                throw new IllegalArgumentException("The qualification " + required
                        + " is needed for an upcoming transport of the driver!");
            }
        }
    }

    private static void validateEmployee(Employee employee) {
        ValidationUtil.validate(employee);
        if (employee.getRole() != Role.DRIVER && !employee.getQualifications().isEmpty()) {
            throw new IllegalArgumentException("Only drivers can have qualifications!");
        }
    }

    public static List<Employee> getEmployeesSortedBySalary(boolean ascending) {
        return EmployeeDao.getEmployeesSortedBySalary(ascending);
    }

    public static List<Employee> getEmployeesSortedByQualificationCount(boolean ascending) {
        return EmployeeDao.getEmployeesSortedByQualificationCount(ascending);
    }

    public static List<Employee> getEmployeesByQualification(Qualification qualification) {
        return EmployeeDao.getEmployeesByQualification(qualification);
    }

    public static List<Employee> getEmployeesBySalaryBetween(BigDecimal min, BigDecimal max) {
        if (min.compareTo(max) > 0) {
            throw new IllegalArgumentException("The minimal salary cannot be more than the maximal!");
        }
        return EmployeeDao.getEmployeesBySalaryBetween(min, max);
    }
}
