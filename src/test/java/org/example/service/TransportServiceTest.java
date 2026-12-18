package org.example.service;

import org.example.DatabaseTest;
import org.example.TestData;
import org.example.configuration.SessionFactoryUtil;
import org.example.dao.TransportDao;
import org.example.entity.Client;
import org.example.entity.Company;
import org.example.entity.Employee;
import org.example.entity.Transport;
import org.example.entity.Vehicle;
import org.example.enums.Qualification;
import org.example.enums.Role;
import org.example.enums.VehicleType;
import org.junit.jupiter.api.BeforeEach;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransportServiceTest extends DatabaseTest {

    private static final String WRONG_YEAR = "The year of the transport dates has to be between 2000 and 2100!";
    private static final String DRIVER_BUSY = "The driver has another transport in this period!";
    private static final String VEHICLE_BUSY = "The vehicle has another transport in this period!";

    private Company company;
    private Client client;
    private Employee driver;
    private Vehicle truck;
    private Vehicle bus;

    @BeforeEach
    void createCompanyWithDriverAndVehicles() {
        company = TestData.saveCompany("office@example.com");
        client = TestData.saveClient();
        driver = TestData.saveEmployee(company, Role.DRIVER);
        truck = TestData.saveVehicle(company, "CA1234AB", VehicleType.TRUCK, 20);
        bus = TestData.saveVehicle(company, "CB5678CD", VehicleType.BUS, 50);
    }

    @Test
    void arrivalCannotBeBeforeDeparture() {
        assertRejected("The arrival date cannot be before the departure date!",
                () -> save(cargo(10, 9), driver, truck));
    }

    @Test
    void yearHasToBeBetween2000And2100() {
        LocalDate first = LocalDate.of(2000, 1, 1);
        LocalDate last = LocalDate.of(2100, 12, 31);
        save(TestData.newCargoTransport(first, first, 1000), driver, truck);
        Transport saved = save(TestData.newCargoTransport(last, last, 1000), driver, truck);

        assertRejected(WRONG_YEAR,
                () -> save(TestData.newCargoTransport(first.minusDays(1), first, 1000), driver, truck));
        assertRejected(WRONG_YEAR,
                () -> save(TestData.newCargoTransport(last, last.plusDays(1), 1000), driver, truck));
        assertRejected(WRONG_YEAR,
                () -> update(saved, TestData.newCargoTransport(LocalDate.of(-5, 1, 1), last, 1000), driver, truck));
    }

    @Test
    void transportCanFinishOnTheSameDay() {
        save(cargo(10, 10), driver, truck);

        assertEquals(1, TransportService.getTransports().size());
    }

    @Test
    void employeeHasToBeDriver() {
        Employee manager = TestData.saveEmployee(company, Role.MANAGER);

        assertRejected("The chosen employee is not a driver!", () -> save(cargo(10, 12), manager, truck));
    }

    @Test
    void driverHasToWorkForTheCompany() {
        Company other = TestData.saveCompany("other@example.com");
        Employee otherDriver = TestData.saveEmployee(other, Role.DRIVER);

        assertRejected("The driver works for another company!", () -> save(cargo(10, 12), otherDriver, truck));
    }

    @Test
    void vehicleHasToBelongToTheCompany() {
        Company other = TestData.saveCompany("other@example.com");
        Vehicle otherTruck = TestData.saveVehicle(other, "PB1111AA", VehicleType.TRUCK, 20);

        assertRejected("The vehicle belongs to another company!", () -> save(cargo(10, 12), driver, otherTruck));
    }

    @Test
    void cargoNeedsWeightAndDescription() {
        Transport withoutWeight = cargo(10, 12);
        withoutWeight.setCargoWeight(null);
        assertRejected("The weight of the cargo is required for cargo transports!",
                () -> save(withoutWeight, driver, truck));

        Transport withoutDescription = cargo(10, 12);
        withoutDescription.setCargoDescription(" ");
        assertRejected("The description of the cargo is required for cargo transports!",
                () -> save(withoutDescription, driver, truck));
    }

    @Test
    void cargoTransportHasNoPassengers() {
        Transport transport = cargo(10, 12);
        transport.setPassengerCount(5);

        assertRejected("A cargo transport cannot have passengers!", () -> save(transport, driver, truck));
    }

    @Test
    void cargoIsNotTransportedByBus() {
        assertRejected("A bus cannot be used for cargo transports!", () -> save(cargo(10, 12), driver, bus));
    }

    @Test
    void cargoIsLimitedByTheCapacityInTons() {
        save(TestData.newCargoTransport(day(10), day(12), 20_000), driver, truck);

        assertRejected("The cargo is heavier than the capacity of the vehicle (20 tons)!",
                () -> save(TestData.newCargoTransport(day(20), day(22), 20_000.5), driver, truck));
    }

    @Test
    void tankerNeedsQualificationForHazardousCargo() {
        Vehicle tanker = TestData.saveVehicle(company, "PB2222BB", VehicleType.TANKER, 20);
        Employee qualified = TestData.saveEmployee(company, Role.DRIVER, Qualification.HAZARDOUS_CARGO);

        assertRejected("The driver has no qualification for hazardous cargo!",
                () -> save(cargo(10, 12), driver, tanker));

        save(cargo(10, 12), qualified, tanker);
        assertEquals(1, TransportService.getTransports().size());
    }

    @Test
    void passengerTransportNeedsPassengerCount() {
        Transport transport = passengers(10, 12, 1);
        transport.setPassengerCount(null);

        assertRejected("The number of passengers is required for passenger transports!",
                () -> save(transport, driver, bus));
    }

    @Test
    void passengerTransportHasNoCargoWeight() {
        Transport transport = passengers(10, 12, 5);
        transport.setCargoWeight(100.0);

        assertRejected("A passenger transport cannot have cargo weight!", () -> save(transport, driver, bus));
    }

    @Test
    void passengerTransportHasNoCargoDescription() {
        Transport transport = passengers(10, 12, 5);
        transport.setCargoDescription("Luggage");

        assertRejected("A passenger transport cannot have a cargo description!", () -> save(transport, driver, bus));
    }

    @Test
    void passengersTravelOnlyByBus() {
        assertRejected("Passengers can be transported only by bus!",
                () -> save(passengers(10, 12, 5), driver, truck));
    }

    @Test
    void passengersAreLimitedByTheCapacity() {
        Employee qualified = TestData.saveEmployee(company, Role.DRIVER, Qualification.PASSENGER_OVER_12);
        save(passengers(10, 12, 50), qualified, bus);

        assertRejected("The passengers are more than the capacity of the vehicle (50)!",
                () -> save(passengers(20, 22, 51), qualified, bus));
    }

    @Test
    void moreThan12PassengersNeedQualification() {
        Employee qualified = TestData.saveEmployee(company, Role.DRIVER, Qualification.PASSENGER_OVER_12);

        save(passengers(10, 12, 12), driver, bus);
        assertRejected("The driver has no qualification for more than 12 passengers!",
                () -> save(passengers(20, 22, 13), driver, bus));
        save(passengers(20, 22, 13), qualified, bus);

        assertEquals(2, TransportService.getTransports().size());
    }

    @Test
    void driverDoesOnlyOneTransportAtATime() {
        Vehicle secondTruck = saveSecondTruck();
        save(cargo(10, 15), driver, truck);

        assertRejected(DRIVER_BUSY, () -> save(cargo(8, 11), driver, secondTruck));
        assertRejected(DRIVER_BUSY, () -> save(cargo(14, 18), driver, secondTruck));
        assertRejected(DRIVER_BUSY, () -> save(cargo(12, 13), driver, secondTruck));
        assertRejected(DRIVER_BUSY, () -> save(cargo(8, 18), driver, secondTruck));
        assertRejected(DRIVER_BUSY, () -> save(cargo(10, 15), driver, secondTruck));
    }

    @Test
    void vehicleDoesOnlyOneTransportAtATime() {
        Employee secondDriver = TestData.saveEmployee(company, Role.DRIVER);
        save(cargo(10, 15), driver, truck);

        assertRejected(VEHICLE_BUSY, () -> save(cargo(14, 18), secondDriver, truck));
    }

    @Test
    void driverCannotStartOnTheDayThePreviousTransportEnds() {
        Vehicle secondTruck = saveSecondTruck();
        save(cargo(10, 15), driver, truck);

        assertRejected(DRIVER_BUSY, () -> save(cargo(15, 18), driver, secondTruck));
        assertRejected(DRIVER_BUSY, () -> save(cargo(8, 10), driver, secondTruck));
    }

    @Test
    void vehicleCannotStartOnTheDayThePreviousTransportEnds() {
        Employee secondDriver = TestData.saveEmployee(company, Role.DRIVER);
        save(cargo(10, 15), driver, truck);

        assertRejected(VEHICLE_BUSY, () -> save(cargo(15, 18), secondDriver, truck));
        assertRejected(VEHICLE_BUSY, () -> save(cargo(8, 10), secondDriver, truck));
    }

    @Test
    void twoOneDayTransportsOnTheSameDayAreRejected() {
        save(cargo(10, 10), driver, truck);

        assertRejected(DRIVER_BUSY, () -> save(cargo(10, 10), driver, saveSecondTruck()));
    }

    @Test
    void nextTransportCanStartOnTheFollowingDay() {
        save(cargo(10, 15), driver, truck);

        save(cargo(16, 18), driver, truck);
        save(cargo(8, 9), driver, truck);

        assertEquals(3, TransportService.getTransports().size());
    }

    @Test
    void editedTransportIsNotComparedToItself() {
        Transport transport = save(cargo(10, 15), driver, truck);

        update(transport, cargo(11, 16), driver, truck);

        assertEquals(day(16), TransportService.getTransport(transport.getId()).getArrivalDate());
    }

    @Test
    void transportCannotBeMovedToBusyDriver() {
        Employee busyDriver = TestData.saveEmployee(company, Role.DRIVER);
        save(cargo(10, 15), busyDriver, saveSecondTruck());
        Transport transport = save(cargo(10, 15), driver, truck);

        assertRejected(DRIVER_BUSY, () -> update(transport, cargo(10, 15), busyDriver, truck));
    }

    @Test
    void transportCannotBeMovedToBusyVehicle() {
        Vehicle busyTruck = saveSecondTruck();
        save(cargo(10, 15), TestData.saveEmployee(company, Role.DRIVER), busyTruck);
        Transport transport = save(cargo(10, 15), driver, truck);

        assertRejected(VEHICLE_BUSY, () -> update(transport, cargo(10, 15), driver, busyTruck));
    }

    @Test
    void paidTransportIsNotInTheUnpaidOnes() {
        Transport transport = save(cargo(10, 12), driver, truck);
        assertEquals(1, TransportService.getUnpaidTransports().size());

        TransportService.setPaid(transport.getId(), true);

        assertTrue(TransportService.getUnpaidTransports().isEmpty());
    }

    @Test
    void transportStaysPaidAfterEditing() {
        Transport transport = save(cargo(10, 12), driver, truck);
        TransportService.setPaid(transport.getId(), true);

        update(transport, cargo(10, 13), driver, truck);

        assertTrue(TransportService.getTransport(transport.getId()).isPaid());
    }

    @Test
    void transportsAreSortedByDestination() {
        save(to("Varna", cargo(1, 2)), driver, truck);
        save(to("Burgas", cargo(3, 4)), driver, truck);
        save(to("Ruse", cargo(5, 6)), driver, truck);

        assertEquals(List.of("Burgas", "Ruse", "Varna"),
                destinations(TransportService.getTransportsSortedByDestination(true)));
        assertEquals(List.of("Varna", "Ruse", "Burgas"),
                destinations(TransportService.getTransportsSortedByDestination(false)));
    }

    @Test
    void transportsAreFoundByPartOfTheDestination() {
        save(to("Veliko Tarnovo", cargo(1, 2)), driver, truck);
        save(to("Varna", cargo(3, 4)), driver, truck);

        assertEquals(List.of("Veliko Tarnovo"), destinations(TransportService.getTransportsByDestination("TARN")));
        assertTrue(TransportService.getTransportsByDestination("Sofia").isEmpty());
        assertTrue(TransportService.getTransportsByDestination("V%a").isEmpty());
        assertTrue(TransportService.getTransportsByDestination("V_rna").isEmpty());
    }

    @Test
    void emptySearchReturnsAllTransports() {
        save(to("Veliko Tarnovo", cargo(1, 2)), driver, truck);
        save(to("Varna", cargo(3, 4)), driver, truck);

        assertEquals(2, TransportService.getTransportsByDestination(null).size());
        assertEquals(2, TransportService.getTransportsByDestination("").size());
        assertEquals(2, TransportService.getTransportsByDestination("  ").size());
    }

    @Test
    void transportsWithEqualDestinationAreSortedByDepartureDate() {
        Transport later = save(to("Varna", cargo(5, 6)), driver, truck);
        Transport earlier = save(to("Varna", cargo(1, 2)), driver, truck);
        Transport burgas = save(to("Burgas", cargo(3, 4)), driver, truck);

        assertEquals(List.of(burgas.getId(), earlier.getId(), later.getId()),
                ids(TransportService.getTransportsSortedByDestination(true)));
        assertEquals(List.of(earlier.getId(), later.getId(), burgas.getId()),
                ids(TransportService.getTransportsSortedByDestination(false)));
    }

    @Test
    void transportListsAreLoadedWithTheirRelationsInOneQuery() {
        Employee qualified = TestData.saveEmployee(company, Role.DRIVER, Qualification.HAZARDOUS_CARGO);
        Vehicle tanker = TestData.saveVehicle(company, "CO1111AA", VehicleType.TANKER, 30);
        save(cargo(10, 12), driver, truck);
        TransportService.createTransport(cargo(10, 12), company.getId(), TestData.saveClient().getId(),
                qualified.getId(), tanker.getId());

        assertOneQuery(TransportService::getTransports);
        assertOneQuery(TransportService::getUnpaidTransports);
        assertOneQuery(() -> TransportService.getTransportsSortedByDestination(true));
        assertOneQuery(() -> TransportService.getTransportsByDestination("Varna"));
        assertOneQuery(() -> SessionFactoryUtil.getSessionFactory().fromSession(
                session -> TransportDao.getUpcomingTransportsOfDriver(session, qualified.getId(), day(1))));
        assertOneQuery(() -> SessionFactoryUtil.getSessionFactory().fromSession(
                session -> TransportDao.getUpcomingTransportsOfVehicle(session, tanker.getId(), day(1))));
    }

    private static void assertOneQuery(Supplier<List<Transport>> query) {
        Statistics statistics = SessionFactoryUtil.getSessionFactory().getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();
        try {
            List<Transport> transports = query.get();
            assertEquals(1, statistics.getPrepareStatementCount());
            // the session is closed here, so this works only if everything was loaded
            transports.forEach(t -> t.getDriver().getQualifications().size());
        } finally {
            statistics.setStatisticsEnabled(false);
        }
    }

    private Transport save(Transport transport, Employee driver, Vehicle vehicle) {
        TransportService.createTransport(transport,
                company.getId(), client.getId(), driver.getId(), vehicle.getId());
        return transport;
    }

    private void update(Transport existing, Transport edited, Employee driver, Vehicle vehicle) {
        TransportService.updateTransport(existing.getId(), edited,
                company.getId(), client.getId(), driver.getId(), vehicle.getId());
    }

    private Vehicle saveSecondTruck() {
        return TestData.saveVehicle(company, "PB3333CC", VehicleType.TRUCK, 20);
    }

    private static Transport cargo(int departureDay, int arrivalDay) {
        return TestData.newCargoTransport(day(departureDay), day(arrivalDay), 1000);
    }

    private static Transport passengers(int departureDay, int arrivalDay, int count) {
        return TestData.newPassengerTransport(day(departureDay), day(arrivalDay), count);
    }

    private static LocalDate day(int dayOfMonth) {
        return LocalDate.of(2026, 3, dayOfMonth);
    }

    private static Transport to(String destination, Transport transport) {
        transport.setDestination(destination);
        return transport;
    }

    private static List<Long> ids(List<Transport> transports) {
        return transports.stream().map(Transport::getId).toList();
    }

    private static List<String> destinations(List<Transport> transports) {
        return transports.stream().map(Transport::getDestination).toList();
    }
}
