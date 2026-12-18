package org.example.service;

import org.example.DatabaseTest;
import org.example.TestData;
import org.example.dto.CompanyRevenueDto;
import org.example.entity.Client;
import org.example.entity.Company;
import org.example.entity.Employee;
import org.example.entity.Transport;
import org.example.entity.Vehicle;
import org.example.enums.Role;
import org.example.enums.VehicleType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompanyServiceTest extends DatabaseTest {

    private static final String DUPLICATE_EMAIL = "A company with this email already exists!";
    private static final String HAS_RELATED_DATA =
            "The company still has employees, vehicles or transports. Delete them first!";

    @Test
    void invalidCompanyIsNotSaved() {
        Company company = TestData.newCompany("office@example.com");
        company.setName("trans express");

        assertRejected("Invalid data:\n - Company name has to start with capital letter!",
                () -> CompanyService.createCompany(company));
        assertTrue(CompanyService.getCompanies().isEmpty());
    }

    @Test
    void emailHasUpTo255Characters() {
        String longest = "a".repeat(64) + "@" + "b".repeat(63) + "." + "c".repeat(63) + "." + "d".repeat(62);
        TestData.saveCompany(longest);
        Company tooLong = TestData.newCompany(longest + "d");

        assertRejected("Invalid data:\n - Email has to be with up to 255 characters!",
                () -> CompanyService.createCompany(tooLong));
        assertEquals(1, CompanyService.getCompanies().size());
    }

    @Test
    void emailIsUnique() {
        TestData.saveCompany("office@example.com");

        assertRejected(DUPLICATE_EMAIL,
                () -> CompanyService.createCompany(TestData.newCompany("office@example.com")));
        assertEquals(1, CompanyService.getCompanies().size());
    }

    @Test
    void companyKeepsItsOwnEmailWhenEdited() {
        Company company = TestData.saveCompany("office@example.com");
        Company edited = TestData.newCompany("office@example.com");
        edited.setName("New Name");

        CompanyService.updateCompany(company.getId(), edited);

        assertEquals("New Name", CompanyService.getCompany(company.getId()).getName());
    }

    @Test
    void companyCannotTakeTheEmailOfAnotherOne() {
        TestData.saveCompany("first@example.com");
        Company second = TestData.saveCompany("second@example.com");

        assertRejected(DUPLICATE_EMAIL,
                () -> CompanyService.updateCompany(second.getId(), TestData.newCompany("first@example.com")));
    }

    @Test
    void companyWithoutRelatedDataIsDeleted() {
        Company company = TestData.saveCompany("office@example.com");

        CompanyService.deleteCompany(company.getId());

        assertTrue(CompanyService.getCompanies().isEmpty());
    }

    @Test
    void companyWithEmployeesIsNotDeleted() {
        Company company = TestData.saveCompany("office@example.com");
        TestData.saveEmployee(company, Role.MANAGER);

        assertRejected(HAS_RELATED_DATA, () -> CompanyService.deleteCompany(company.getId()));
    }

    @Test
    void companyWithVehiclesIsNotDeleted() {
        Company company = TestData.saveCompany("office@example.com");
        TestData.saveVehicle(company, "CA1234AB", VehicleType.TRUCK, 20);

        assertRejected(HAS_RELATED_DATA, () -> CompanyService.deleteCompany(company.getId()));
    }

    @Test
    void missingCompanyIsReported() {
        assertRejected("Company with id 999 does not exist!", () -> CompanyService.getCompany(999));
    }

    @Test
    void companiesAreSortedByName() {
        saveCompany("Bravo Trans", "bravo@example.com");
        saveCompany("Alfa Trans", "alfa@example.com");
        saveCompany("Charlie Trans", "charlie@example.com");

        assertEquals(List.of("Alfa Trans", "Bravo Trans", "Charlie Trans"),
                names(CompanyService.getCompaniesSortedByName(true)));
        assertEquals(List.of("Charlie Trans", "Bravo Trans", "Alfa Trans"),
                names(CompanyService.getCompaniesSortedByName(false)));
    }

    @Test
    void companiesAreFoundByPartOfTheName() {
        saveCompany("Trans Express", "express@example.com");
        saveCompany("Fast Cargo", "cargo@example.com");

        assertEquals(List.of("Trans Express"), names(CompanyService.getCompaniesByName("EXPR")));
        assertTrue(CompanyService.getCompaniesByName("bus").isEmpty());
    }

    @Test
    void percentAndUnderscoreAreOrdinaryCharactersInTheSearch() {
        saveCompany("Cargo 100%", "percent@example.com");
        saveCompany("Cargo_Trans", "underscore@example.com");
        saveCompany("Cargo 1000", "cargo@example.com");

        assertEquals(List.of("Cargo 100%"), names(CompanyService.getCompaniesByName("%")));
        assertEquals(List.of("Cargo_Trans"), names(CompanyService.getCompaniesByName("_")));
        assertTrue(CompanyService.getCompaniesByName("c%o").isEmpty());
    }

    @Test
    void emptySearchReturnsAllCompanies() {
        saveCompany("Trans Express", "express@example.com");
        saveCompany("Fast Cargo", "cargo@example.com");

        assertEquals(2, CompanyService.getCompaniesByName(null).size());
        assertEquals(2, CompanyService.getCompaniesByName("").size());
        assertEquals(2, CompanyService.getCompaniesByName("  ").size());
        assertEquals(List.of("Fast Cargo"), names(CompanyService.getCompaniesByName(" cargo ")));
    }

    @Test
    void searchDoesNotDependOnTheLanguageOfTheComputer() {
        saveCompany("Vidin Trans", "vidin@example.com");
        Locale original = Locale.getDefault();
        Locale.setDefault(Locale.forLanguageTag("tr-TR"));
        try {
            assertEquals(List.of("Vidin Trans"), names(CompanyService.getCompaniesByName("VIDIN")));
        } finally {
            Locale.setDefault(original);
        }
    }

    @Test
    void companyWithoutCompletedTransportsHasZeroRevenue() {
        Client client = TestData.saveClient();
        Company withFutureTransport = saveCompany("Alfa Trans", "alfa@example.com");
        saveTransport(withFutureTransport, client, "CA1111AA", "300.00", LocalDate.now().plusDays(1));
        saveCompany("Bravo Trans", "bravo@example.com");

        List<CompanyRevenueDto> companies = CompanyService.getCompaniesSortedByRevenue(true);

        assertEquals(List.of("Alfa Trans", "Bravo Trans"), revenueNames(companies));
        assertAmount("0", companies.get(0).getRevenue());
        assertAmount("0", companies.get(1).getRevenue());
    }

    @Test
    void companiesAreSortedByRevenue() {
        saveCompaniesWithRevenue();

        assertEquals(List.of("Bravo Trans", "Charlie Trans", "Alfa Trans"),
                revenueNames(CompanyService.getCompaniesSortedByRevenue(true)));
        assertEquals(List.of("Alfa Trans", "Charlie Trans", "Bravo Trans"),
                revenueNames(CompanyService.getCompaniesSortedByRevenue(false)));
    }

    @Test
    void companiesWithRevenueAtLeastIncludeTheLimit() {
        saveCompaniesWithRevenue();

        assertEquals(List.of("Alfa Trans", "Charlie Trans"),
                revenueNames(CompanyService.getCompaniesWithRevenueAtLeast(new BigDecimal("100"))));
        assertEquals(List.of("Alfa Trans"),
                revenueNames(CompanyService.getCompaniesWithRevenueAtLeast(new BigDecimal("100.01"))));
    }

    // Alfa 300, Bravo 0, Charlie 100
    private static void saveCompaniesWithRevenue() {
        Client client = TestData.saveClient();
        LocalDate yesterday = LocalDate.now().minusDays(1);
        saveTransport(saveCompany("Alfa Trans", "alfa@example.com"), client, "CA1111AA", "300.00", yesterday);
        saveCompany("Bravo Trans", "bravo@example.com");
        saveTransport(saveCompany("Charlie Trans", "charlie@example.com"), client, "CA2222BB", "100.00", yesterday);
    }

    private static void saveTransport(Company company, Client client, String registrationNumber,
                                      String price, LocalDate arrival) {
        Employee driver = TestData.saveEmployee(company, Role.DRIVER);
        Vehicle truck = TestData.saveVehicle(company, registrationNumber, VehicleType.TRUCK, 20);
        Transport transport = TestData.newCargoTransport(arrival, arrival, 1000);
        transport.setPrice(new BigDecimal(price));
        TransportService.createTransport(transport, company.getId(), client.getId(), driver.getId(), truck.getId());
    }

    private static Company saveCompany(String name, String email) {
        Company company = TestData.newCompany(email);
        company.setName(name);
        CompanyService.createCompany(company);
        return company;
    }

    private static List<String> revenueNames(List<CompanyRevenueDto> companies) {
        return companies.stream().map(CompanyRevenueDto::getName).toList();
    }

    private static List<String> names(List<Company> companies) {
        return companies.stream().map(Company::getName).toList();
    }
}
