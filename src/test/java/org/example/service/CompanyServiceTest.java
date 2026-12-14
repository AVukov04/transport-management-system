package org.example.service;

import org.example.DatabaseTest;
import org.example.TestData;
import org.example.entity.Company;
import org.example.enums.Role;
import org.example.enums.VehicleType;
import org.junit.jupiter.api.Test;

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
}
