package io.github.sachintha_madubashana.retech.retechrepairmanagement.model;

import java.math.BigDecimal;

public record DashboardStats(
        long totalCustomers,
        long activeRepairs,
        long repairsDueThisWeek,
        long readyForCollectionRepairs,
        BigDecimal readyForCollectionValue,
        long lowStockParts,
        BigDecimal todayRevenue,
        BigDecimal yesterdayRevenue
) {
}