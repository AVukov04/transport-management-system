package org.example.service;

import org.example.dao.EmployeeDao;
import org.example.dao.TransportDao;
import org.example.entity.Company;
import org.example.entity.Employee;
import org.example.entity.Transport;
import org.example.enums.Qualification;
import org.example.enums.Role;
import org.example.validator.TransportValidator;
import org.example.validator.ValidationUtil;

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
        Employee employee = EmployeeDao.getEmployee(id);
        if (employee == null) {
            throw new IllegalArgumentException("Employee with id " + id + " does not exist!");
        }
        return employee;
    }

    public static void updateEmployee(long id, Employee employee) {
        Employee existing = getEmployee(id);
        employee.setCompany(existing.getCompany());
        validateEmployee(employee);
        if (existing.getRole() == Role.DRIVER && employee.getRole() != Role.DRIVER
                && EmployeeDao.hasTransports(id)) {
            throw new IllegalArgumentException("The employee is a driver of existing transports, the role cannot be changed!");
        }
        checkUpcomingTransports(id, employee);
        EmployeeDao.updateEmployee(id, employee);
    }

    public static void deleteEmployee(long id) {
        getEmployee(id);
        if (EmployeeDao.hasTransports(id)) {
            throw new IllegalArgumentException("The employee is a driver of existing transports. Delete them first!");
        }
        EmployeeDao.deleteEmployee(id);
    }

    private static void checkUpcomingTransports(long id, Employee employee) {
        for (Transport transport : TransportDao.getUpcomingTransportsOfDriver(id, LocalDate.now())) {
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
