package org.example.service;

import org.example.DatabaseTest;
import org.example.TestData;
import org.example.entity.Company;
import org.example.entity.Employee;
import org.example.entity.Transport;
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

    @Test
    void qualificationForUpcomingTankerTransportIsKept() {
        Employee driver = TestData.saveEmployee(company, Role.DRIVER, Qualification.HAZARDOUS_CARGO);
        Vehicle tanker = TestData.saveVehicle(company, "CA1234AB", VehicleType.TANKER, 20);
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        saveTransport(TestData.newCargoTransport(tomorrow, tomorrow, 1000), driver, tanker);

        assertRejected("The qualification HAZARDOUS_CARGO is needed for an upcoming transport of the driver!",
                () -> EmployeeService.updateEmployee(driver.getId(), TestData.newEmployee(Role.DRIVER)));
    }

    @Test
    void qualificationForUpcomingTransportOfManyPassengersIsKept() {
        Employee driver = TestData.saveEmployee(company, Role.DRIVER, Qualification.PASSENGER_OVER_12);
        Vehicle bus = TestData.saveVehicle(company, "CA1234AB", VehicleType.BUS, 50);
        LocalDate today = LocalDate.now();
        saveTransport(TestData.newPassengerTransport(today.minusDays(1), today, 20), driver, bus);

        assertRejected("The qualification PASSENGER_OVER_12 is needed for an upcoming transport of the driver!",
                () -> EmployeeService.updateEmployee(driver.getId(), TestData.newEmployee(Role.DRIVER)));
    }

    @Test
    void qualificationForFinishedTransportCanBeRemoved() {
        Employee driver = TestData.saveEmployee(company, Role.DRIVER, Qualification.HAZARDOUS_CARGO);
        Vehicle tanker = TestData.saveVehicle(company, "CA1234AB", VehicleType.TANKER, 20);
        LocalDate yesterday = LocalDate.now().minusDays(1);
        saveTransport(TestData.newCargoTransport(yesterday, yesterday, 1000), driver, tanker);

        EmployeeService.updateEmployee(driver.getId(), TestData.newEmployee(Role.DRIVER));

        assertTrue(EmployeeService.getEmployee(driver.getId()).getQualifications().isEmpty());
    }

    @Test
    void qualificationNotNeededByUpcomingTransportsCanBeRemoved() {
        Employee driver = TestData.saveEmployee(company, Role.DRIVER,
                Qualification.HAZARDOUS_CARGO, Qualification.PASSENGER_OVER_12);
        Vehicle tanker = TestData.saveVehicle(company, "CA1234AB", VehicleType.TANKER, 20);
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        saveTransport(TestData.newCargoTransport(tomorrow, tomorrow, 1000), driver, tanker);

        EmployeeService.updateEmployee(driver.getId(), TestData.newEmployee(Role.DRIVER, Qualification.HAZARDOUS_CARGO));

        assertEquals(Set.of(Qualification.HAZARDOUS_CARGO),
                EmployeeService.getEmployee(driver.getId()).getQualifications());
    }

    private Employee saveDriverWithTransport() {
        Employee driver = TestData.saveEmployee(company, Role.DRIVER);
        Vehicle truck = TestData.saveVehicle(company, "CA1234AB", VehicleType.TRUCK, 20);
        LocalDate day = LocalDate.of(2026, 3, 10);
        TransportService.createTransport(TestData.newCargoTransport(day, day, 1000),
                company.getId(), TestData.saveClient().getId(), driver.getId(), truck.getId());
        return driver;
    }

    private void saveTransport(Transport transport, Employee driver, Vehicle vehicle) {
        TransportService.createTransport(transport, company.getId(), TestData.saveClient().getId(),
                driver.getId(), vehicle.getId());
    }
}
