package org.example.service;

import org.example.dao.CompanyDao;
import org.example.dto.CompanyRevenueDto;
import org.example.entity.Company;
import org.example.validator.ValidationUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class CompanyService {

    public static void createCompany(Company company) {
        ValidationUtil.validate(company);
        if (CompanyDao.findByEmail(company.getEmail()) != null) {
            throw new IllegalArgumentException("A company with this email already exists!");
        }
        CompanyDao.createCompany(company);
    }

    public static List<Company> getCompanies() {
        return CompanyDao.getCompanies();
    }

    public static Company getCompany(long id) {
        Company company = CompanyDao.getCompany(id);
        if (company == null) {
            throw new IllegalArgumentException("Company with id " + id + " does not exist!");
        }
        return company;
    }

    public static void updateCompany(long id, Company company) {
        Company existing = getCompany(id);
        ValidationUtil.validate(company);
        Company sameEmail = CompanyDao.findByEmail(company.getEmail());
        if (sameEmail != null && !sameEmail.getId().equals(existing.getId())) {
            throw new IllegalArgumentException("A company with this email already exists!");
        }
        CompanyDao.updateCompany(id, company);
    }

    public static void deleteCompany(long id) {
        getCompany(id);
        if (CompanyDao.hasRelatedData(id)) {
            throw new IllegalArgumentException(
                    "The company still has employees, vehicles or transports. Delete them first!");
        }
        CompanyDao.deleteCompany(id);
    }

    public static List<Company> getCompaniesSortedByName(boolean ascending) {
        return CompanyDao.getCompaniesSortedByName(ascending);
    }

    public static List<Company> getCompaniesByName(String name) {
        if (name == null || name.isBlank()) {
            return CompanyDao.getCompanies();
        }
        return CompanyDao.getCompaniesByName(name.strip());
    }

    public static List<CompanyRevenueDto> getCompaniesSortedByRevenue(boolean ascending) {
        return CompanyDao.getCompaniesSortedByRevenue(ascending, LocalDate.now());
    }

    public static List<CompanyRevenueDto> getCompaniesWithRevenueAtLeast(BigDecimal minRevenue) {
        return CompanyDao.getCompaniesWithRevenueAtLeast(minRevenue, LocalDate.now());
    }
}
