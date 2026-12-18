package org.example.menu;

import org.example.dto.CompanyRevenueDto;
import org.example.entity.Company;
import org.example.service.CompanyService;

import static org.example.menu.ConsoleInput.*;
import static org.example.menu.ConsoleOutput.money;
import static org.example.menu.ConsoleOutput.printAll;

public class CompanyMenu {

    public static void show() {
        System.out.println("""

                --- Companies ---
                1. Add
                2. List
                3. Edit
                4. Delete
                5. Sort by name
                6. Search by name
                7. Sort by revenue
                8. Filter by minimal revenue""");
        switch (readString("Choice")) {
            case "1" -> {
                CompanyService.createCompany(readCompany());
                System.out.println("The company was added.");
            }
            case "2" -> printAll(CompanyService.getCompanies(), CompanyMenu::format);
            case "3" -> {
                long id = readLong("Company id");
                CompanyService.updateCompany(id, readCompany());
                System.out.println("The company was updated.");
            }
            case "4" -> {
                CompanyService.deleteCompany(readLong("Company id"));
                System.out.println("The company was deleted.");
            }
            case "5" -> printAll(CompanyService.getCompaniesSortedByName(readYesNo("Ascending")),
                    CompanyMenu::format);
            case "6" -> printAll(CompanyService.getCompaniesByName(readString("Name (empty for all)")),
                    CompanyMenu::format);
            case "7" -> printAll(CompanyService.getCompaniesSortedByRevenue(readYesNo("Ascending")),
                    CompanyMenu::formatRevenue);
            case "8" -> printAll(CompanyService.getCompaniesWithRevenueAtLeast(readBigDecimal("Minimal revenue")),
                    CompanyMenu::formatRevenue);
            default -> System.out.println("Invalid choice!");
        }
    }

    static String formatRevenue(CompanyRevenueDto company) {
        return "#" + company.getId() + " " + company.getName() + " | revenue: " + money(company.getRevenue());
    }

    private static String format(Company c) {
        return "#" + c.getId() + " " + c.getName() + " | " + c.getAddress()
                + " | " + c.getPhoneNumber() + " | " + c.getEmail();
    }

    private static Company readCompany() {
        Company company = new Company();
        company.setName(readString("Name"));
        company.setAddress(readString("Address"));
        company.setPhoneNumber(readString("Phone number"));
        company.setEmail(readString("Email"));
        return company;
    }
}
