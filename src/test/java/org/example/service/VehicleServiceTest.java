package org.example.service;

import org.example.DatabaseTest;
import org.example.TestData;
import org.example.entity.Company;
import org.example.entity.Employee;
import org.example.entity.Vehicle;
import org.example.enums.Role;
import org.example.enums.VehicleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VehicleServiceTest extends DatabaseTest {

    private static final String DUPLICATE_NUMBER = "A vehicle with this registration number already exists!";
    private static final String USED_IN_TRANSPORTS =
            "The vehicle is used in transports, its type cannot be changed and its capacity cannot be reduced!";

    private Company company;
    private Vehicle truck;

    @BeforeEach
    void createTruck() {
        company = TestData.saveCompany("office@example.com");
        truck = TestData.saveVehicle(company, "CA1234AB", VehicleType.TRUCK, 20);
    }

    @Test
    void registrationNumberIsUnique() {
        assertRejected(DUPLICATE_NUMBER, () -> VehicleService.createVehicle(
                TestData.newVehicle("CA1234AB", VehicleType.BUS, 50), company.getId()));
    }

    @Test
    void vehicleCannotTakeTheNumberOfAnotherOne() {
        Vehicle bus = TestData.saveVehicle(company, "CB5678CD", VehicleType.BUS, 50);

        assertRejected(DUPLICATE_NUMBER, () -> VehicleService.updateVehicle(
                bus.getId(), TestData.newVehicle("CA1234AB", VehicleType.BUS, 50)));
    }

    @Test
    void unusedVehicleCanBeChangedFreely() {
        VehicleService.updateVehicle(truck.getId(), TestData.newVehicle("CA1234AB", VehicleType.TANKER, 5));

        Vehicle saved = VehicleService.getVehicle(truck.getId());
        assertEquals(VehicleType.TANKER, saved.getVehicleType());
        assertEquals(5, saved.getCapacity());
    }

    @Test
    void usedVehicleKeepsItsType() {
        saveTransportWithTruck();

        assertRejected(USED_IN_TRANSPORTS, () -> VehicleService.updateVehicle(
                truck.getId(), TestData.newVehicle("CA1234AB", VehicleType.TANKER, 20)));
    }

    @Test
    void capacityOfUsedVehicleCanOnlyGrow() {
        saveTransportWithTruck();

        assertRejected(USED_IN_TRANSPORTS, () -> VehicleService.updateVehicle(
                truck.getId(), TestData.newVehicle("CA1234AB", VehicleType.TRUCK, 19)));

        VehicleService.updateVehicle(truck.getId(), TestData.newVehicle("CA1234AB", VehicleType.TRUCK, 25));
        assertEquals(25, VehicleService.getVehicle(truck.getId()).getCapacity());
    }

    @Test
    void onlyUnusedVehicleIsDeleted() {
        Vehicle unused = TestData.saveVehicle(company, "CB5678CD", VehicleType.BUS, 50);
        saveTransportWithTruck();

        assertRejected("The vehicle is used in transports. Delete them first!",
                () -> VehicleService.deleteVehicle(truck.getId()));

        VehicleService.deleteVehicle(unused.getId());
        assertTrue(VehicleService.getVehicles().stream().noneMatch(v -> v.getId().equals(unused.getId())));
    }

    private void saveTransportWithTruck() {
        Employee driver = TestData.saveEmployee(company, Role.DRIVER);
        LocalDate day = LocalDate.of(2026, 3, 10);
        TransportService.createTransport(TestData.newCargoTransport(day, day, 1000),
                company.getId(), TestData.saveClient().getId(), driver.getId(), truck.getId());
    }
}
