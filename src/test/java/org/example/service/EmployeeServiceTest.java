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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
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
    void driverWithUpcomingTransportKeepsTheRole() {
        Employee driver = saveDriverWithTransport(LocalDate.now());

        assertRejected("The employee is a driver of upcoming transports, the role cannot be changed!",
                () -> EmployeeService.updateEmployee(driver.getId(), TestData.newEmployee(Role.MANAGER)));
        assertEquals(Role.DRIVER, EmployeeService.getEmployee(driver.getId()).getRole());
    }

    @Test
    void driverWithOnlyFinishedTransportsCanChangeTheRole() {
        Employee driver = saveDriverWithTransport(LocalDate.now().minusDays(1));

        EmployeeService.updateEmployee(driver.getId(), TestData.newEmployee(Role.MANAGER));

        assertEquals(Role.MANAGER, EmployeeService.getEmployee(driver.getId()).getRole());
    }

    @Test
    void driverWithTransportsIsNotDeleted() {
        Employee driver = saveDriverWithTransport(LocalDate.now().minusDays(1));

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

    @Test
    void employeesAreSortedBySalary() {
        Employee low = saveDriver("1500.00");
        Employee high = saveDriver("3000.00");
        Employee middle = saveDriver("2000.00");

        assertEquals(List.of(low.getId(), middle.getId(), high.getId()),
                ids(EmployeeService.getEmployeesSortedBySalary(true)));
        assertEquals(List.of(high.getId(), middle.getId(), low.getId()),
                ids(EmployeeService.getEmployeesSortedBySalary(false)));
    }

    @Test
    void employeesWithEqualSalaryAreSortedByName() {
        Employee petrov = saveDriver("2000.00", "Petrov");
        Employee angelov = saveDriver("2000.00", "Angelov");
        Employee low = saveDriver("1500.00", "Zhelev");

        assertEquals(List.of(low.getId(), angelov.getId(), petrov.getId()),
                ids(EmployeeService.getEmployeesSortedBySalary(true)));
        assertEquals(List.of(angelov.getId(), petrov.getId(), low.getId()),
                ids(EmployeeService.getEmployeesSortedBySalary(false)));
        assertEquals(List.of(angelov.getId(), petrov.getId()), ids(EmployeeService.getEmployeesBySalaryBetween(
                new BigDecimal("2000.00"), new BigDecimal("2000.00"))));
    }

    @Test
    void employeesWithEqualQualificationCountAreSortedBySalary() {
        Employee none = saveDriver("2000.00");
        Employee both = saveDriver("2000.00", Qualification.HAZARDOUS_CARGO, Qualification.PASSENGER_OVER_12);
        Employee oneLowSalary = saveDriver("1500.00", Qualification.HAZARDOUS_CARGO);
        Employee oneHighSalary = saveDriver("3000.00", Qualification.PASSENGER_OVER_12);

        assertEquals(List.of(both.getId(), oneHighSalary.getId(), oneLowSalary.getId(), none.getId()),
                ids(EmployeeService.getEmployeesSortedByQualificationCount(false)));
        assertEquals(List.of(none.getId(), oneHighSalary.getId(), oneLowSalary.getId(), both.getId()),
                ids(EmployeeService.getEmployeesSortedByQualificationCount(true)));
    }

    @Test
    void employeesAreFilteredByQualification() {
        Employee hazardous = saveDriver("2000.00", Qualification.HAZARDOUS_CARGO);
        saveDriver("2000.00", Qualification.PASSENGER_OVER_12);
        TestData.saveEmployee(company, Role.MANAGER);

        assertEquals(List.of(hazardous.getId()),
                ids(EmployeeService.getEmployeesByQualification(Qualification.HAZARDOUS_CARGO)));
    }

    @Test
    void salaryRangeIncludesBothLimits() {
        saveDriver("1499.99");
        Employee min = saveDriver("1500.00");
        Employee max = saveDriver("2500.00");
        saveDriver("2500.01");

        assertEquals(List.of(min.getId(), max.getId()), ids(EmployeeService.getEmployeesBySalaryBetween(
                new BigDecimal("1500.00"), new BigDecimal("2500.00"))));
    }

    @Test
    void salaryRangeWithMinAboveMaxIsRejected() {
        assertRejected("The minimal salary cannot be more than the maximal!",
                () -> EmployeeService.getEmployeesBySalaryBetween(new BigDecimal("3000"), new BigDecimal("1000")));
    }

    private Employee saveDriverWithTransport(LocalDate day) {
        Employee driver = TestData.saveEmployee(company, Role.DRIVER);
        Vehicle truck = TestData.saveVehicle(company, "CA1234AB", VehicleType.TRUCK, 20);
        TransportService.createTransport(TestData.newCargoTransport(day, day, 1000),
                company.getId(), TestData.saveClient().getId(), driver.getId(), truck.getId());
        return driver;
    }

    private void saveTransport(Transport transport, Employee driver, Vehicle vehicle) {
        TransportService.createTransport(transport, company.getId(), TestData.saveClient().getId(),
                driver.getId(), vehicle.getId());
    }

    private Employee saveDriver(String salary, Qualification... qualifications) {
        Employee employee = TestData.newEmployee(Role.DRIVER, qualifications);
        employee.setSalary(new BigDecimal(salary));
        EmployeeService.createEmployee(employee, company.getId());
        return employee;
    }

    private Employee saveDriver(String salary, String lastName) {
        Employee employee = TestData.newEmployee(Role.DRIVER);
        employee.setSalary(new BigDecimal(salary));
        employee.setLastName(lastName);
        EmployeeService.createEmployee(employee, company.getId());
        return employee;
    }

    private static List<Long> ids(List<Employee> employees) {
        return employees.stream().map(Employee::getId).toList();
    }
}
