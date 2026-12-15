package io.github.sachintha_madubashana.retech.retechrepairmanagement.service;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.*;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class DashboardService {
    private static final int PAGE_SIZE = 100;

    private static final RepairStatus RECEIVED_STATUS = new RepairStatus("Received");
    private static final RepairStatus DIAGNOSING_STATUS = new RepairStatus("Diagnosing");
    private static final RepairStatus IN_PROGRESS_STATUS = new RepairStatus("In Progress");
    private static final RepairStatus READY_STATUS = new RepairStatus("Ready for Collection");

    private static final List<RepairStatus> ACTIVE_STATUSES = List.of(
            RECEIVED_STATUS,
            DIAGNOSING_STATUS,
            IN_PROGRESS_STATUS
    );
    private static final List<RepairStatus> READY_STATUSES = List.of(READY_STATUS);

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

    public Result<DashboardStats> getStats() {
        try {
            long totalCustomers = customerService.count("");
            List<RepairRecord> activeRepairs = findRepairs(ACTIVE_STATUSES);
            List<RepairRecord> readyRepairs = findRepairs(READY_STATUSES);
            List<SpareParts> spareParts = findSpareParts();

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
            long lowStockParts = spareParts.stream()
                    .filter(part -> part.getStockQuantity() != null && part.getReorderLevel() != null)
                    .filter(part -> part.getStockQuantity() <= part.getReorderLevel())
                    .count();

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
        } catch (RuntimeException _) {
            return Result.error("Unable to retrieve dashboard statistics", "Dashboard statistics could not be retrieved.");
        }
    }

    public Result<RepairStats> getSummaryRepairStats(){
        Result<Long> receivedCount = repairRecordService.getTotalCount(null, List.of(RECEIVED_STATUS));
        Result<Long> diagnosingCount = repairRecordService.getTotalCount(null, List.of(DIAGNOSING_STATUS));
        Result<Long> inProgressCount = repairRecordService.getTotalCount(null, List.of(IN_PROGRESS_STATUS));
        Result<Long> readyCount = repairRecordService.getTotalCount(null, List.of(READY_STATUS));
        Result<Long> totalCount = repairRecordService.getTotalCount(null, List.of(RECEIVED_STATUS, DIAGNOSING_STATUS, IN_PROGRESS_STATUS, READY_STATUS));

        if(receivedCount.isError() || diagnosingCount.isError() || inProgressCount.isError() || readyCount.isError() || totalCount.isError()) {
            return Result.error("Unable to retrieve repair statistics", "Repair statistics could not be retrieved.");
        }

        return Result.success("Repair statistics retrieved successfully", new RepairStats(
                receivedCount.data(),
                diagnosingCount.data(),
                inProgressCount.data(),
                readyCount.data(),
                totalCount.data()
        ));
    }

    private Result<BigDecimal> getRevenueFor(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();
        return invoiceService.getPaidAmountBetween(start, end);
    }

    private List<RepairRecord> findRepairs(List<RepairStatus> statuses) {
        List<RepairRecord> records = new ArrayList<>();
        for (int page = 0; ; page++) {
            Result<List<RepairRecord>> result = repairRecordService.findByStatus(statuses, page, PAGE_SIZE);
            if (result.isError() || result.data() == null) {
                throw new IllegalStateException("Repair records could not be retrieved.");
            }

            records.addAll(result.data());
            if (result.data().size() < PAGE_SIZE) {
                return records;
            }
        }
    }

    private List<SpareParts> findSpareParts() {
        List<SpareParts> spareParts = new ArrayList<>();
        for (int page = 0; ; page++) {
            Result<List<SpareParts>> result = sparePartService.find(null, null, page, PAGE_SIZE);
            if (result.isError() || result.data() == null) {
                throw new IllegalStateException("Spare parts could not be retrieved.");
            }

            spareParts.addAll(result.data());
            if (result.data().size() < PAGE_SIZE) {
                return spareParts;
            }
        }
    }
}
