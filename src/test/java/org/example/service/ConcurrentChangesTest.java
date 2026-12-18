package org.example.service;

import org.example.DatabaseTest;
import org.example.TestData;
import org.example.configuration.SessionFactoryUtil;
import org.example.dao.EmployeeDao;
import org.example.dao.TransportDao;
import org.example.dao.VehicleDao;
import org.example.entity.Client;
import org.example.entity.Company;
import org.example.entity.Employee;
import org.example.entity.Transport;
import org.example.entity.Vehicle;
import org.example.enums.Role;
import org.example.enums.VehicleType;
import org.hibernate.Session;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// the first user holds a lock and saves a transport, while the second one tries to make a conflicting change
class ConcurrentChangesTest extends DatabaseTest {

    private final LocalDate tomorrow = LocalDate.now().plusDays(1);

    private Company company;
    private Client client;
    private Employee driver;
    private Vehicle truck;

    @BeforeEach
    void createCompanyWithDriverAndTruck() {
        company = TestData.saveCompany("office@example.com");
        client = TestData.saveClient();
        driver = TestData.saveEmployee(company, Role.DRIVER);
        truck = TestData.saveVehicle(company, "CA1234AB", VehicleType.TRUCK, 20);
    }

    @Test
    void driverIsNotGivenTwoTransportsAtTheSameTime() {
        Vehicle secondTruck = TestData.saveVehicle(company, "CB5678CD", VehicleType.TRUCK, 20);

        assertSecondUserIsRejected("The driver has another transport in this period!",
                session -> EmployeeDao.lockEmployee(session, driver.getId()),
                () -> createTransport(driver, secondTruck));
        assertEquals(1, TransportService.getTransports().size());
    }

    @Test
    void vehicleIsNotGivenTwoTransportsAtTheSameTime() {
        Employee secondDriver = TestData.saveEmployee(company, Role.DRIVER);

        assertSecondUserIsRejected("The vehicle has another transport in this period!",
                session -> VehicleDao.lockVehicle(session, truck.getId()),
                () -> createTransport(secondDriver, truck));
        assertEquals(1, TransportService.getTransports().size());
    }

    @Test
    void transportIsNotMovedToDriverWhoIsBeingGivenAnotherOne() {
        Employee secondDriver = TestData.saveEmployee(company, Role.DRIVER);
        Vehicle secondTruck = TestData.saveVehicle(company, "CB5678CD", VehicleType.TRUCK, 20);
        Transport existing = createTransport(secondDriver, secondTruck);

        assertSecondUserIsRejected("The driver has another transport in this period!",
                session -> EmployeeDao.lockEmployee(session, driver.getId()),
                () -> TransportService.updateTransport(existing.getId(), newTransport(),
                        company.getId(), client.getId(), driver.getId(), secondTruck.getId()));
    }

    @Test
    void roleIsNotChangedWhileTheDriverIsGivenTransport() {
        assertSecondUserIsRejected("The employee is a driver of upcoming transports, the role cannot be changed!",
                session -> EmployeeDao.lockEmployee(session, driver.getId()),
                () -> EmployeeService.updateEmployee(driver.getId(), TestData.newEmployee(Role.MANAGER)));
        assertEquals(Role.DRIVER, EmployeeService.getEmployee(driver.getId()).getRole());
    }

    @Test
    void typeIsNotChangedWhileTheVehicleIsGivenTransport() {
        assertSecondUserIsRejected("A bus cannot be used for cargo transports!",
                session -> VehicleDao.lockVehicle(session, truck.getId()),
                () -> VehicleService.updateVehicle(truck.getId(),
                        TestData.newVehicle("CA1234AB", VehicleType.BUS, 50)));
        assertEquals(VehicleType.TRUCK, VehicleService.getVehicle(truck.getId()).getVehicleType());
    }

    private void assertSecondUserIsRejected(String reason, Consumer<Session> lock, Runnable secondUser) {
        CompletableFuture<Void> second = SessionFactoryUtil.getSessionFactory().fromTransaction(session -> {
            lock.accept(session);
            CompletableFuture<Void> waiting = CompletableFuture.runAsync(secondUser);
            assertThrows(TimeoutException.class, () -> waiting.get(500, TimeUnit.MILLISECONDS));
            TransportDao.createTransport(session, transportOfFirstUser());
            return waiting;
        });

        ExecutionException exception = assertThrows(ExecutionException.class, () -> second.get(10, TimeUnit.SECONDS));
        assertInstanceOf(IllegalArgumentException.class, exception.getCause());
        String message = exception.getCause().getMessage();
        assertTrue(message.endsWith(reason), message);
    }

    private Transport transportOfFirstUser() {
        Transport transport = newTransport();
        transport.setCompany(company);
        transport.setClient(client);
        transport.setDriver(driver);
        transport.setVehicle(truck);
        return transport;
    }

    private Transport createTransport(Employee driver, Vehicle vehicle) {
        Transport transport = newTransport();
        TransportService.createTransport(transport,
                company.getId(), client.getId(), driver.getId(), vehicle.getId());
        return transport;
    }

    private Transport newTransport() {
        return TestData.newCargoTransport(tomorrow, tomorrow, 1000);
    }
}
