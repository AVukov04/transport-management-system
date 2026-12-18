package org.example.menu;

import org.example.entity.Employee;
import org.example.enums.Qualification;
import org.example.enums.Role;
import org.example.service.EmployeeService;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import static org.example.menu.ConsoleInput.*;
import static org.example.menu.ConsoleOutput.money;
import static org.example.menu.ConsoleOutput.printAll;

public class EmployeeMenu {

    public static void show() {
        System.out.println("""

                --- Employees ---
                1. Add
                2. List
                3. Edit
                4. Delete
                5. Sort by salary
                6. Sort by number of qualifications
                7. Filter by qualification
                8. Filter by salary range""");
        switch (readString("Choice")) {
            case "1" -> {
                long companyId = readLong("Company id");
                EmployeeService.createEmployee(readEmployee(), companyId);
                System.out.println("The employee was added.");
            }
            case "2" -> printAll(EmployeeService.getEmployees(), EmployeeMenu::format);
            case "3" -> {
                long id = readLong("Employee id");
                EmployeeService.updateEmployee(id, readEmployee());
                System.out.println("The employee was updated.");
            }
            case "4" -> {
                EmployeeService.deleteEmployee(readLong("Employee id"));
                System.out.println("The employee was deleted.");
            }
            case "5" -> printAll(EmployeeService.getEmployeesSortedBySalary(readYesNo("Ascending")),
                    EmployeeMenu::format);
            case "6" -> printAll(EmployeeService.getEmployeesSortedByQualificationCount(readYesNo("Ascending")),
                    EmployeeMenu::format);
            case "7" -> printAll(EmployeeService.getEmployeesByQualification(
                    readEnum("Qualification", Qualification.class)), EmployeeMenu::format);
            case "8" -> printAll(EmployeeService.getEmployeesBySalaryBetween(
                    readBigDecimal("Minimal salary"), readBigDecimal("Maximal salary")), EmployeeMenu::format);
            default -> System.out.println("Invalid choice!");
        }
    }

    private static String format(Employee e) {
        String qualifications = e.getQualifications().isEmpty() ? "none" : e.getQualifications().stream()
                .sorted()
                .map(Enum::name)
                .collect(Collectors.joining(", "));
        return "#" + e.getId() + " " + e.getFirstName() + " " + e.getLastName() + " | " + e.getRole()
                + " | salary: " + money(e.getSalary()) + " | qualifications: " + qualifications
                + " | company: " + e.getCompany().getName();
    }

    private static Employee readEmployee() {
        Employee employee = new Employee();
        employee.setFirstName(readString("First name"));
        employee.setLastName(readString("Last name"));
        employee.setPhoneNumber(readString("Phone number"));
        employee.setEmail(readString("Email"));
        employee.setSalary(readBigDecimal("Salary"));
        employee.setRole(readEnum("Role", Role.class));
        Set<Qualification> qualifications = new HashSet<>();
        if (employee.getRole() == Role.DRIVER) {
            for (Qualification q : Qualification.values()) {
                if (readYesNo("Has qualification " + q)) {
                    qualifications.add(q);
                }
            }
        }
        employee.setQualifications(qualifications);
        return employee;
    }
}
