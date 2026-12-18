package org.example.service;

import org.example.dao.ClientDao;
import org.example.dao.CompanyDao;
import org.example.dao.EmployeeDao;
import org.example.dao.TransportDao;
import org.example.dto.ClientDebtDto;
import org.example.dto.CompanyRevenueDto;
import org.example.dto.DriverStatsDto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ReportService {

    public static long getTotalTransports() {
        return TransportDao.countCompletedTransports(LocalDate.now());
    }

    public static BigDecimal getTotalRevenue() {
        return TransportDao.revenueUntil(LocalDate.now());
    }

    public static List<DriverStatsDto> getDriverStats() {
        return EmployeeDao.getDriverStats(LocalDate.now());
    }

    public static BigDecimal getRevenueBetween(LocalDate from, LocalDate to) {
        return TransportDao.revenueBetween(from, periodEnd(from, to));
    }

    public static List<CompanyRevenueDto> getCompaniesRevenueBetween(LocalDate from, LocalDate to) {
        return CompanyDao.getCompaniesRevenueBetween(from, periodEnd(from, to));
    }

    // also upcoming transports, the same ones as the list of unpaid transports
    public static BigDecimal getUnpaidAmount() {
        return TransportDao.unpaidAmount();
    }

    public static List<ClientDebtDto> getClientsWithDebt() {
        return ClientDao.getClientsWithDebt();
    }

    // transports that have not arrived yet are not revenue
    private static LocalDate periodEnd(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("The start date cannot be after the end date!");
        }
        LocalDate today = LocalDate.now();
        return to.isAfter(today) ? today : to;
    }
}
