package io.github.sachintha_madubashana.retech.retechrepairmanagement.service;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.ReportStatusData;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.InvoiceRepository;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Slf4j
public class ReportService {

    private final InvoiceRepository invoiceRepository;

    public ReportService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    // Service methods
    public Result<ReportStatusData> getReportStatsData(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            return Result.error("'from' and 'to' dates must not be null");
        }

        long days = ChronoUnit.DAYS.between(from, to) + 1;

        if (days <= 0) {
            return Result.error("'from' date must be before or equal to 'to' date");
        }

        try {
            long invoiceCount = invoiceRepository.countBetween(from, to);
            BigDecimal totalRevenue = invoiceRepository.sumPaidAmountBetween(from.atStartOfDay(), to.plusDays(1).atStartOfDay());
            ReportStatusData reportStatusData = getReportStatusData(from, to, invoiceCount, totalRevenue, days);

            return Result.success("Report statistics data retrieved successfully", reportStatusData);
        } catch (Exception e) {
            log.error("Failed to retrieve report statistics data.", e);
            return Result.error("Failed to retrieve report statistics data: " + e.getMessage());
        }
    }

    // Calculates report statistics
    private ReportStatusData getReportStatusData(LocalDate from, LocalDate to, long invoiceCount, BigDecimal totalRevenue, long days) {
        BigDecimal averageInvoiceValue = invoiceCount > 0 ? totalRevenue.divide(BigDecimal.valueOf(invoiceCount), RoundingMode.UNNECESSARY) : BigDecimal.ZERO;
        long averageRepairsPerDay = Math.round((double) invoiceCount / days);

        LocalDate lastFrom = from.minusDays(days);
        LocalDate lastTo = to.minusDays(days);
        BigDecimal lastTotalRevenue = invoiceRepository.sumPaidAmountBetween(lastFrom.atStartOfDay(), lastTo.plusDays(1).atStartOfDay());

        double totalRevenuePercentage = lastTotalRevenue.compareTo(BigDecimal.ZERO) > 0
                ? totalRevenue.subtract(lastTotalRevenue).divide(lastTotalRevenue, RoundingMode.HALF_UP).doubleValue() * 100
                : 0.0;

        return new ReportStatusData(
                totalRevenue,
                totalRevenuePercentage,
                (int) invoiceCount,
                averageRepairsPerDay,
                averageInvoiceValue,
                (int) invoiceCount
        );
    }
}
