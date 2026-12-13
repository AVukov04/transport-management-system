package org.example.service;

import org.example.dao.EmployeeDao;
import org.example.entity.Company;
import org.example.entity.Employee;
import org.example.enums.Role;
import org.example.validator.ValidationUtil;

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
        EmployeeDao.updateEmployee(id, employee);
    }

    public static void deleteEmployee(long id) {
        getEmployee(id);
        if (EmployeeDao.hasTransports(id)) {
            throw new IllegalArgumentException("The employee is a driver of existing transports. Delete them first!");
        }
        EmployeeDao.deleteEmployee(id);
    }

    private static void validateEmployee(Employee employee) {
        ValidationUtil.validate(employee);
        if (employee.getRole() != Role.DRIVER && !employee.getQualifications().isEmpty()) {
            throw new IllegalArgumentException("Only drivers can have qualifications!");
        }
    }
}
