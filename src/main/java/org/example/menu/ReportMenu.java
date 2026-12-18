package org.example.menu;

import org.example.dto.DriverStatsDto;
import org.example.service.ReportService;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.example.menu.ConsoleInput.readDate;
import static org.example.menu.ConsoleInput.readString;
import static org.example.menu.ConsoleOutput.money;
import static org.example.menu.ConsoleOutput.printAll;

public class ReportMenu {

    public static void show() {
        System.out.println("""

                --- Reports ---
                1. Total number and total sum of the transports
                2. Drivers: number of transports and revenue of each
                3. Revenue for a period
                4. Revenue of each company for a period""");
        switch (readString("Choice")) {
            case "1" -> {
                System.out.println("Total transports: " + ReportService.getTotalTransports());
                System.out.println("Total sum: " + money(ReportService.getTotalRevenue()));
            }
            case "2" -> printAll(ReportService.getDriverStats(), ReportMenu::formatDriver);
            case "3" -> {
                LocalDate from = readDate("From");
                LocalDate to = readDate("To");
                BigDecimal revenue = ReportService.getRevenueBetween(from, to);
                System.out.println("Revenue from " + from + " to " + to + " (by arrival date): " + money(revenue));
            }
            case "4" -> printAll(ReportService.getCompaniesRevenueBetween(readDate("From"), readDate("To")),
                    CompanyMenu::formatRevenue);
            default -> System.out.println("Invalid choice!");
        }
    }

    private static String formatDriver(DriverStatsDto driver) {
        return "#" + driver.getId() + " " + driver.getFirstName() + " " + driver.getLastName()
                + " | transports: " + driver.getTransportCount() + " | revenue: " + money(driver.getRevenue());
    }
}
