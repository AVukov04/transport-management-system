package org.example.service;

import org.example.DatabaseTest;
import org.example.TestData;
import org.example.dto.CompanyRevenueDto;
import org.example.dto.DriverStatsDto;
import org.example.entity.Client;
import org.example.entity.Company;
import org.example.entity.Employee;
import org.example.entity.Transport;
import org.example.entity.Vehicle;
import org.example.enums.Role;
import org.example.enums.VehicleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReportServiceTest extends DatabaseTest {

    private final LocalDate today = LocalDate.now();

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
    void withoutTransportsTheTotalsAreZero() {
        assertEquals(0, ReportService.getTotalTransports());
        assertAmount("0", ReportService.getTotalRevenue());
    }

    @Test
    void totalsCountOnlyCompletedTransports() {
        save(arrivingOn(today.minusDays(10)), "100.00");
        save(arrivingOn(today), "200.00");
        save(arrivingOn(today.plusDays(5)), "400.00");

        assertEquals(2, ReportService.getTotalTransports());
        assertAmount("300.00", ReportService.getTotalRevenue());
    }

    @Test
    void periodIncludesBothLimits() {
        save(arrivingOn(today.minusDays(20)), "100.00");
        save(arrivingOn(today.minusDays(15)), "200.00");
        save(arrivingOn(today.minusDays(10)), "400.00");

        assertAmount("300.00", ReportService.getRevenueBetween(today.minusDays(20), today.minusDays(15)));
    }

    @Test
    void periodEndingInTheFutureCountsOnlyCompletedTransports() {
        save(arrivingOn(today.minusDays(1)), "100.00");
        save(arrivingOn(today.plusDays(1)), "400.00");

        assertAmount("100.00", ReportService.getRevenueBetween(today.minusDays(30), today.plusDays(30)));
    }

    @Test
    void periodWithStartAfterEndIsRejected() {
        assertRejected("The start date cannot be after the end date!",
                () -> ReportService.getRevenueBetween(today, today.minusDays(1)));
    }

    @Test
    void driverStatsIncludeDriversWithoutTransports() {
        Employee idle = TestData.saveEmployee(company, Role.DRIVER);
        TestData.saveEmployee(company, Role.MANAGER);
        save(arrivingOn(today.minusDays(10)), "100.00");
        save(arrivingOn(today.minusDays(5)), "200.00");
        save(arrivingOn(today.plusDays(5)), "400.00");

        List<DriverStatsDto> stats = ReportService.getDriverStats();

        assertEquals(List.of(driver.getId(), idle.getId()), stats.stream().map(DriverStatsDto::getId).toList());
        assertEquals(2, stats.get(0).getTransportCount());
        assertAmount("300.00", stats.get(0).getRevenue());
        assertEquals(0, stats.get(1).getTransportCount());
        assertAmount("0", stats.get(1).getRevenue());
    }

    @Test
    void companiesRevenueForPeriodIncludesCompaniesWithoutTransports() {
        Company other = TestData.saveCompany("other@example.com");
        other.setName("Other Trans");
        CompanyService.updateCompany(other.getId(), other);
        save(arrivingOn(today.minusDays(40)), "100.00");
        save(arrivingOn(today.minusDays(10)), "200.00");

        List<CompanyRevenueDto> companies =
                ReportService.getCompaniesRevenueBetween(today.minusDays(30), today);

        assertEquals(List.of("Other Trans", "Trans Express"),
                companies.stream().map(CompanyRevenueDto::getName).toList());
        assertAmount("0", companies.get(0).getRevenue());
        assertAmount("200.00", companies.get(1).getRevenue());
    }

    private void save(Transport transport, String price) {
        transport.setPrice(new BigDecimal(price));
        TransportService.createTransport(transport,
                company.getId(), client.getId(), driver.getId(), truck.getId());
    }

    private static Transport arrivingOn(LocalDate arrival) {
        return TestData.newCargoTransport(arrival, arrival, 1000);
    }
}
