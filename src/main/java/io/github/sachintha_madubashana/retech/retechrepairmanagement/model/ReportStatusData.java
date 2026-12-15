package io.github.sachintha_madubashana.retech.retechrepairmanagement.model;

import java.math.BigDecimal;

public record ReportStatusData(
        BigDecimal totalRevenue,
        double totalRevenuePercentage,
        int repairsCompleted,
        long averageRepairsPerDay,
        BigDecimal averageInvoiceValue,
        int invoiceCount) {
}
