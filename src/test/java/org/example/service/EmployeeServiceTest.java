package org.example.service;

import org.example.DatabaseTest;
import org.example.TestData;
import org.example.entity.Company;
import org.example.entity.Employee;
import org.example.entity.Vehicle;
import org.example.enums.Qualification;
import org.example.enums.Role;
import org.example.enums.VehicleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmployeeServiceTest extends DatabaseTest {

    private static final String ONLY_DRIVERS = "Only drivers can have qualifications!";

    private Company company;

    @BeforeEach
    void createCompany() {
        company = TestData.saveCompany("office@example.com");
    }

    @Test
    void qualificationsOfDriverAreSaved() {
        Employee driver = TestData.saveEmployee(company, Role.DRIVER,
                Qualification.HAZARDOUS_CARGO, Qualification.PASSENGER_OVER_12);

        assertEquals(Set.of(Qualification.HAZARDOUS_CARGO, Qualification.PASSENGER_OVER_12),
                EmployeeService.getEmployee(driver.getId()).getQualifications());
    }

    @Test
    void onlyDriversHaveQualifications() {
        assertRejected(ONLY_DRIVERS, () -> EmployeeService.createEmployee(
                TestData.newEmployee(Role.CASHIER, Qualification.HAZARDOUS_CARGO), company.getId()));
        assertTrue(EmployeeService.getEmployees().isEmpty());
    }

    @Test
    void driverLosesQualificationsWhenTheRoleIsChanged() {
        Employee driver = TestData.saveEmployee(company, Role.DRIVER, Qualification.HAZARDOUS_CARGO);

        assertRejected(ONLY_DRIVERS, () -> EmployeeService.updateEmployee(
                driver.getId(), TestData.newEmployee(Role.MANAGER, Qualification.HAZARDOUS_CARGO)));

        EmployeeService.updateEmployee(driver.getId(), TestData.newEmployee(Role.MANAGER));
        Employee saved = EmployeeService.getEmployee(driver.getId());
        assertEquals(Role.MANAGER, saved.getRole());
        assertTrue(saved.getQualifications().isEmpty());
    }

    @Test
    void driverWithTransportsKeepsTheRole() {
        Employee driver = saveDriverWithTransport();

        assertRejected("The employee is a driver of existing transports, the role cannot be changed!",
                () -> EmployeeService.updateEmployee(driver.getId(), TestData.newEmployee(Role.MANAGER)));
    }

    @Test
    void driverWithTransportsIsNotDeleted() {
        Employee driver = saveDriverWithTransport();

        assertRejected("The employee is a driver of existing transports. Delete them first!",
                () -> EmployeeService.deleteEmployee(driver.getId()));
    }

    @Test
    void employeeWithoutTransportsIsDeleted() {
        Employee driver = TestData.saveEmployee(company, Role.DRIVER, Qualification.HAZARDOUS_CARGO);

        EmployeeService.deleteEmployee(driver.getId());

        assertTrue(EmployeeService.getEmployees().isEmpty());
    }

    private Employee saveDriverWithTransport() {
        Employee driver = TestData.saveEmployee(company, Role.DRIVER);
        Vehicle truck = TestData.saveVehicle(company, "CA1234AB", VehicleType.TRUCK, 20);
        LocalDate day = LocalDate.of(2026, 3, 10);
        TransportService.createTransport(TestData.newCargoTransport(day, day, 1000),
                company.getId(), TestData.saveClient().getId(), driver.getId(), truck.getId());
        return driver;
    }
}
