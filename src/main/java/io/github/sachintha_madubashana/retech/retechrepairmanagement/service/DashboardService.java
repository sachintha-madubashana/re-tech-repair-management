package io.github.sachintha_madubashana.retech.retechrepairmanagement.service;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.*;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Objects;

@Slf4j
public class DashboardService {
    private static final List<RepairStatusCode> ACTIVE_STATUSES = List.of(
            RepairStatusCode.RECEIVED,
            RepairStatusCode.DIAGNOSING,
            RepairStatusCode.IN_PROGRESS
    );
    private static final List<RepairStatusCode> READY_STATUSES = List.of(RepairStatusCode.READY_FOR_COLLECTION);

    private final CustomerService customerService;
    private final RepairRecordService repairRecordService;
    private final SparePartService sparePartService;
    private final InvoiceService invoiceService;

    public DashboardService(CustomerService customerService, RepairRecordService repairRecordService, SparePartService sparePartService, InvoiceService invoiceService) {
        this.customerService = customerService;
        this.repairRecordService = repairRecordService;
        this.sparePartService = sparePartService;
        this.invoiceService = invoiceService;
    }

    // Service methods
    public Result<DashboardStats> getStats(int dataLimit) {
        try {
            long totalCustomers = customerService.count(null);
            List<RepairRecord> activeRepairs = findRepairs(toRepairStatuses(ACTIVE_STATUSES), dataLimit);
            List<RepairRecord> readyRepairs = findRepairs(toRepairStatuses(READY_STATUSES), dataLimit);
            int lowStockParts = sparePartService.findLowStockSpareParts().data().size();

            LocalDate today = LocalDate.now(ZoneId.systemDefault());
            LocalDate endOfWeek = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
            long repairsDueThisWeek = activeRepairs.stream()
                    .filter(repair -> repair.getEstimatedCompletionDate() != null)
                    .filter(repair -> !repair.getEstimatedCompletionDate().isBefore(today)
                            && !repair.getEstimatedCompletionDate().isAfter(endOfWeek))
                    .count();
            BigDecimal readyForCollectionValue = readyRepairs.stream()
                    .map(RepairRecord::getFinalServiceCharge)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            Result<BigDecimal> todayRevenue = getRevenueFor(today);
            Result<BigDecimal> yesterdayRevenue = getRevenueFor(today.minusDays(1));
            if (todayRevenue.isError() || yesterdayRevenue.isError()
                    || todayRevenue.data() == null || yesterdayRevenue.data() == null) {
                return Result.error("Unable to retrieve dashboard statistics", "Invoice revenue could not be retrieved.");
            }

            return Result.success("Dashboard statistics retrieved successfully",
                    new DashboardStats(
                            totalCustomers,
                            activeRepairs.size(),
                            repairsDueThisWeek,
                            readyRepairs.size(),
                            readyForCollectionValue,
                            lowStockParts,
                            todayRevenue.data(),
                            yesterdayRevenue.data()
                    )
            );
        } catch (RuntimeException exception) {
            log.error("Failed to retrieve dashboard statistics.", exception);
            return Result.error("Unable to retrieve dashboard statistics", "Dashboard statistics could not be retrieved.");
        }
    }

    public Result<RepairStats> getSummaryRepairStats() {
        RepairStatus receivedStatus = RepairStatusCode.RECEIVED.toRepairStatus();
        RepairStatus diagnosingStatus = RepairStatusCode.DIAGNOSING.toRepairStatus();
        RepairStatus inProgressStatus = RepairStatusCode.IN_PROGRESS.toRepairStatus();
        RepairStatus readyStatus = RepairStatusCode.READY_FOR_COLLECTION.toRepairStatus();

        Result<Long> receivedCount = repairRecordService.getTotalCount(null, List.of(receivedStatus));
        Result<Long> diagnosingCount = repairRecordService.getTotalCount(null, List.of(diagnosingStatus));
        Result<Long> inProgressCount = repairRecordService.getTotalCount(null, List.of(inProgressStatus));
        Result<Long> readyCount = repairRecordService.getTotalCount(null, List.of(readyStatus));
        Result<Long> totalCount = repairRecordService.getTotalCount(null, List.of(receivedStatus, diagnosingStatus, inProgressStatus, readyStatus));

        if (receivedCount.isError() || diagnosingCount.isError() || inProgressCount.isError() || readyCount.isError() || totalCount.isError()) {
            return Result.error("Unable to retrieve repair statistics", "Repair statistics could not be retrieved.");
        }

        return Result.success("Repair statistics retrieved successfully",
                new RepairStats(
                        receivedCount.data(),
                        diagnosingCount.data(),
                        inProgressCount.data(),
                        readyCount.data(),
                        totalCount.data()
                )
        );
    }

    // Utility methods
    private List<RepairStatus> toRepairStatuses(List<RepairStatusCode> statuses) {
        return statuses.stream().map(RepairStatusCode::toRepairStatus).toList();
    }

    private Result<BigDecimal> getRevenueFor(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();
        return invoiceService.getPaidAmountBetween(start, end);
    }

    private List<RepairRecord> findRepairs(List<RepairStatus> statuses, int dataLimit) {
        Result<List<RepairRecord>> result = repairRecordService.findByStatus(statuses, 0, dataLimit);
        if (result.isError() || result.data() == null) {
            throw new IllegalStateException("Repair records could not be retrieved.");
        }

        return result.data();
    }
}
