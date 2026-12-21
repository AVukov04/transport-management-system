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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VehicleServiceTest extends DatabaseTest {

    private static final String DUPLICATE_NUMBER = "A vehicle with this registration number already exists!";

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
    void registrationNumberHasOnlyLatinLetters() {
        // looks the same as CA1234AB, but is written in Cyrillic
        assertRejected("Invalid data:\n - Registration number has to look like CA1234AB, with Latin letters!",
                () -> VehicleService.createVehicle(
                        TestData.newVehicle("СА1234АВ", VehicleType.BUS, 50), company.getId()));
    }

    @Test
    void unusedVehicleCanBeChangedFreely() {
        VehicleService.updateVehicle(truck.getId(), TestData.newVehicle("CA1234AB", VehicleType.TANKER, 5));

        Vehicle saved = VehicleService.getVehicle(truck.getId());
        assertEquals(VehicleType.TANKER, saved.getVehicleType());
        assertEquals(5, saved.getCapacity());
    }

    @Test
    void capacityHasToBeEnoughForUpcomingTransports() {
        Transport transport = saveTransportWithTruck(LocalDate.now(), 10_000);

        assertRejected(neededFor(transport, "The cargo is heavier than the capacity of the vehicle (9 tons)!"),
                () -> changeTruck(VehicleType.TRUCK, 9));
        assertEquals(20, VehicleService.getVehicle(truck.getId()).getCapacity());

        changeTruck(VehicleType.TRUCK, 10);
        assertEquals(10, VehicleService.getVehicle(truck.getId()).getCapacity());
    }

    @Test
    void typeHasToBeSuitableForUpcomingTransports() {
        Transport transport = saveTransportWithTruck(LocalDate.now().plusDays(1), 1000);

        assertRejected(neededFor(transport, "A bus cannot be used for cargo transports!"),
                () -> changeTruck(VehicleType.BUS, 50));
        assertRejected(neededFor(transport, "The driver has no qualification for hazardous cargo!"),
                () -> changeTruck(VehicleType.TANKER, 20));
    }

    @Test
    void truckOfQualifiedDriverCanBecomeTanker() {
        saveTransportWithTruck(LocalDate.now().plusDays(1), 1000, Qualification.HAZARDOUS_CARGO);

        changeTruck(VehicleType.TANKER, 20);

        assertEquals(VehicleType.TANKER, VehicleService.getVehicle(truck.getId()).getVehicleType());
    }

    @Test
    void finishedTransportsDoNotLimitTheVehicle() {
        saveTransportWithTruck(LocalDate.now().minusDays(1), 10_000);

        changeTruck(VehicleType.BUS, 5);

        assertEquals(VehicleType.BUS, VehicleService.getVehicle(truck.getId()).getVehicleType());
    }

    @Test
    void onlyUnusedVehicleIsDeleted() {
        Vehicle unused = TestData.saveVehicle(company, "CB5678CD", VehicleType.BUS, 50);
        saveTransportWithTruck(LocalDate.now().minusDays(1), 1000);

        assertRejected("The vehicle is used in transports. Delete them first!",
                () -> VehicleService.deleteVehicle(truck.getId()));

        VehicleService.deleteVehicle(unused.getId());
        assertTrue(VehicleService.getVehicles().stream().noneMatch(v -> v.getId().equals(unused.getId())));
    }

    private Transport saveTransportWithTruck(LocalDate day, double weight, Qualification... qualifications) {
        Employee driver = TestData.saveEmployee(company, Role.DRIVER, qualifications);
        Transport transport = TestData.newCargoTransport(day, day, weight);
        TransportService.createTransport(transport,
                company.getId(), TestData.saveClient().getId(), driver.getId(), truck.getId());
        return transport;
    }

    private void changeTruck(VehicleType type, int capacity) {
        VehicleService.updateVehicle(truck.getId(), TestData.newVehicle("CA1234AB", type, capacity));
    }

    private static String neededFor(Transport transport, String reason) {
        return "The vehicle is needed for upcoming transport #" + transport.getId() + ": " + reason;
    }
}
