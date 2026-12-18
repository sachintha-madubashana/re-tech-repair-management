package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NavigationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NotificationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.*;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.navigation.ScenesManager;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.AppServices;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.DashboardService;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.RepairRecordService;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.CurrencyFormater;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertMessage;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.RepairStatusSummaryCard;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.ScrollableList;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.StatsCard;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.row.RecentRepairRow;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import lombok.extern.slf4j.Slf4j;
import org.kordamp.ikonli.feather.Feather;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

@Slf4j
public class DashboardController {

    private static final int RECENT_REPAIRS_LIMIT = 20;
    private static final int STATUS_LIMIT = 100;

    private final DashboardService dashboardService;
    private final RepairRecordService repairRecordService;

    private final ObservableList<RepairRecord> recentRepairsList = FXCollections.observableArrayList();
    private final ObservableList<RepairStatusSummaryCard.Status> repairStatusesList = FXCollections.observableArrayList();
    private final ObjectProperty<DashboardStats> dashboardStatsProperty = new SimpleObjectProperty<>(new DashboardStats(0, 0, 0, 0, BigDecimal.ZERO, 0, BigDecimal.ZERO, BigDecimal.ZERO));

    @FXML
    private VBox root;

    public DashboardController() {
        this.dashboardService = AppServices.getInstance().getDashboardService();
        this.repairRecordService = AppServices.getInstance().getRepairRecordService();
    }

    @FXML
    public void initialize() {
        loadDashboardData();

        StatsCard totalCustomersCard = createStatsCard(
                Feather.USERS,
                stats -> String.format(Locale.ROOT, "%,d", stats.totalCustomers()),
                "Total Customers",
                stats -> "Registered customers");

        StatsCard pendingRepairsCard = createStatsCard(
                Feather.CLOCK,
                stats -> String.format(Locale.ROOT, "%,d", stats.activeRepairs()),
                "Active Repairs",
                stats -> String.format(Locale.ROOT, "%,d due this week", stats.repairsDueThisWeek()));

        StatsCard totalRepairsCard = createStatsCard(
                Feather.ACTIVITY,
                stats -> String.format(Locale.ROOT, "%,d", stats.readyForCollectionRepairs()),
                RepairStatusCode.READY_FOR_COLLECTION.displayName(),
                stats -> formatCurrency(stats.readyForCollectionValue()) + " value");

        StatsCard lowStockParts = createStatsCard(
                Feather.CHECK_CIRCLE,
                stats -> String.format(Locale.ROOT, "%,d", stats.lowStockParts()),
                "Low-Stock Parts",
                stats -> "At or below reorder level");

        StatsCard todayRevenueCard = createStatsCard(
                Feather.CREDIT_CARD,
                stats -> formatCurrency(stats.todayRevenue()),
                "Today's Revenue",
                stats -> formatRevenueChange(stats.todayRevenue(), stats.yesterdayRevenue()));

        HBox statsCardsContainer = new HBox(20, totalCustomersCard, totalRepairsCard, pendingRepairsCard, lowStockParts, todayRevenueCard);
        HBox.setHgrow(statsCardsContainer, Priority.ALWAYS);

        RepairStatusSummaryCard repairStatusSummaryCard = createSummaryCard();
        ScrollableList<RepairRecord> recentRepairs = createRecentRepairs();
        HBox.setHgrow(recentRepairs, Priority.ALWAYS);

        HBox repairDetailsContainer = new HBox(20, recentRepairs, repairStatusSummaryCard);
        VBox.setVgrow(repairDetailsContainer, Priority.ALWAYS);

        root.getChildren().addAll(statsCardsContainer, repairDetailsContainer);
    }

    // UI component creation methods
    private StatsCard createStatsCard(Feather icon, Function<DashboardStats, String> value, String title, Function<DashboardStats, String> description) {
        StatsCard statsCard = new StatsCard(icon, "", title, "");

        statsCard.numberProperty().bind(
                Bindings.createStringBinding(
                        () -> value.apply(dashboardStatsProperty.get()), dashboardStatsProperty
                )
        );
        statsCard.descriptionProperty().bind(
                Bindings.createStringBinding(
                        () -> description.apply(dashboardStatsProperty.get()), dashboardStatsProperty
                )
        );

        HBox.setHgrow(statsCard, Priority.ALWAYS);
        return statsCard;
    }

    private RepairStatusSummaryCard createSummaryCard() {
        RepairStatusSummaryCard repairStatusSummaryCard = new RepairStatusSummaryCard(
                "Repair Status Summary",
                "This month",
                repairStatusesList
        );
        repairStatusSummaryCard.setOnReportAction(() -> root.fireEvent(new NavigationEvent(ScenesManager.REPORTS)));
        return repairStatusSummaryCard;
    }

    private ScrollableList<RepairRecord> createRecentRepairs() {
        ScrollableList<RepairRecord> recentRepairs = new ScrollableList<>(RecentRepairRow::new);
        Button viewAllRepairsButton = new Button("View all repairs   ›");
        viewAllRepairsButton.setOnAction(e -> {
            root.fireEvent(new NavigationEvent(ScenesManager.REPAIR_HISTORY));
            e.consume();
        });

        recentRepairs.setHeaderText("Recent Repair Requests", viewAllRepairsButton);
        recentRepairs.setColumnHeader(RecentRepairRow.createColumnHeader());
        recentRepairs.setItems(recentRepairsList);

        return recentRepairs;
    }

    // Data loading in background method
    private void loadDashboardData() {
        Task<DashboardData> loadStatsTask = new Task<>() {
            @Override
            protected DashboardData call() {
                return new DashboardData(
                        dashboardService.getSummaryRepairStats(),
                        repairRecordService.find(null, List.of(), 0, RECENT_REPAIRS_LIMIT),
                        dashboardService.getStats(STATUS_LIMIT)
                );
            }
        };

        loadStatsTask.setOnSucceeded(e -> {
            DashboardData data = loadStatsTask.getValue();

            Result<RepairStats> repairStatsResult = data.repairStatsResult();
            if (repairStatsResult.isError() || repairStatsResult.data() == null) {
                triggerNotification("Failed to fetch repair summary statistics: " + repairStatsResult.message());
            } else {
                mapRepairStatsToSummaryCard(repairStatsResult.data());
            }

            Result<List<RepairRecord>> recentRepairsResult = data.recentRepairsResult();
            if (recentRepairsResult.isError() || recentRepairsResult.data() == null) {
                triggerNotification("Failed to fetch recent repairs: " + recentRepairsResult.message());
            } else {
                recentRepairsList.setAll(recentRepairsResult.data());
            }

            Result<DashboardStats> statsResult = data.dashboardStatsResult();
            if (statsResult.isError() || statsResult.data() == null) {
                triggerNotification("Failed to fetch dashboard statistics: " + statsResult.message());
                dashboardStatsProperty.set(new DashboardStats(0, 0, 0, 0, BigDecimal.ZERO, 0, BigDecimal.ZERO, BigDecimal.ZERO));
            } else {
                dashboardStatsProperty.set(statsResult.data());
            }
        });

        loadStatsTask.setOnFailed(e -> {
            log.error("Failed to load dashboard data.", loadStatsTask.getException());
            triggerNotification("Failed to load dashboard data: " + loadStatsTask.getException().getMessage());
        });

        Thread thread = new Thread(loadStatsTask, "Dashboard Data Loader");
        thread.setDaemon(true);
        thread.start();
    }

    // Utility methods
    private void triggerNotification(String message) {
        root.fireEvent(new NotificationEvent(new Notification("Data Fetching Error", message, AlertMessage.Type.ERROR)));
    }

    private void mapRepairStatsToSummaryCard(RepairStats stats) {
        repairStatusesList.setAll(List.of(
                new RepairStatusSummaryCard.Status(RepairStatusCode.RECEIVED.displayName(), (int) stats.receivedRepairs(), RepairStatusSummaryCard.Accent.AMBER),
                new RepairStatusSummaryCard.Status(RepairStatusCode.DIAGNOSING.displayName(), (int) stats.diagnosingRepairs(), RepairStatusSummaryCard.Accent.YELLOW),
                new RepairStatusSummaryCard.Status(RepairStatusCode.IN_PROGRESS.displayName(), (int) stats.inProgressRepairs(), RepairStatusSummaryCard.Accent.BLUE),
                new RepairStatusSummaryCard.Status(RepairStatusCode.READY_FOR_COLLECTION.displayName(), (int) stats.readyForCollectionRepairs(), RepairStatusSummaryCard.Accent.GREEN)
        ));
    }

    private String formatCurrency(BigDecimal amount) {
        return CurrencyFormater.formatAmount(amount);
    }

    private String formatRevenueChange(BigDecimal todayRevenue, BigDecimal yesterdayRevenue) {
        if (yesterdayRevenue.signum() == 0) {
            return todayRevenue.signum() == 0 ? "No revenue yesterday" : "New revenue today";
        }

        BigDecimal percentage = todayRevenue.subtract(yesterdayRevenue)
                .multiply(BigDecimal.valueOf(100))
                .divide(yesterdayRevenue, 1, RoundingMode.HALF_UP);
        String prefix = percentage.signum() > 0 ? "+" : "";
        return prefix + percentage.toPlainString() + "% vs yesterday";
    }

    // Data holder class for dashboard data
    private record DashboardData(Result<RepairStats> repairStatsResult, Result<List<RepairRecord>> recentRepairsResult,
                                 Result<DashboardStats> dashboardStatsResult) {
    }
}