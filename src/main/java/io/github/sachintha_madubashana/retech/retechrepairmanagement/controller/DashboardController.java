package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NavigationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NotificationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.*;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.navigation.ScenesManager;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.AppServices;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.CurrencyFormater;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertMessage;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.RepairStatusSummaryCard;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.ScrollableList;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.StatsCard;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.row.RecentRepairRow;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.feather.Feather;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;

public class DashboardController {

    @FXML
    private VBox root;

    private ObservableList<RepairRecord> recentRepairsList;
    private ObservableList<RepairStatusSummaryCard.Status> repairStatuses;

    @FXML
    public void initialize() {
        recentRepairsList = FXCollections.observableArrayList();
        repairStatuses = FXCollections.observableArrayList();
        getRecentRepairs();
        getSummaryStats();
        DashboardStats stats = getDashboardStats();

        StatsCard totalCustomersCard = new StatsCard(Feather.USERS, String.format(Locale.ROOT, "%,d", stats.totalCustomers()), "Total Customers", "Registered customers");
        HBox.setHgrow(totalCustomersCard, Priority.ALWAYS);
        StatsCard pendingRepairsCard = new StatsCard(Feather.CLOCK, String.format(Locale.ROOT, "%,d", stats.activeRepairs()), "Active Repairs", String.format(Locale.ROOT, "%,d due this week", stats.repairsDueThisWeek()));
        HBox.setHgrow(pendingRepairsCard, Priority.ALWAYS);
        StatsCard totalRepairsCard = new StatsCard(Feather.ACTIVITY, String.format(Locale.ROOT, "%,d", stats.readyForCollectionRepairs()), "Ready for Collection", formatCurrency(stats.readyForCollectionValue()) + " value");
        HBox.setHgrow(totalRepairsCard, Priority.ALWAYS);
        StatsCard lowStockParts = new StatsCard(Feather.CHECK_CIRCLE, String.format(Locale.ROOT, "%,d", stats.lowStockParts()), "Low-Stock Parts", "At or below reorder level");
        HBox.setHgrow(lowStockParts, Priority.ALWAYS);
        StatsCard todayRevenueCard = new StatsCard(Feather.CREDIT_CARD, formatCurrency(stats.todayRevenue()), "Today's Revenue", formatRevenueChange(stats.todayRevenue(), stats.yesterdayRevenue()));
        HBox.setHgrow(todayRevenueCard, Priority.ALWAYS);

        HBox statsCardsContainer = new HBox(20, totalCustomersCard, totalRepairsCard, pendingRepairsCard, lowStockParts, todayRevenueCard);
        HBox.setHgrow(statsCardsContainer, Priority.ALWAYS);

        RepairStatusSummaryCard repairStatusSummaryCard = createSummaryCard();
        ScrollableList<RepairRecord> recentRepairs = createRecentRepairs();
        HBox.setHgrow(recentRepairs, Priority.ALWAYS);

        HBox repairDetailsContainer = new HBox(20, recentRepairs, repairStatusSummaryCard);
        VBox.setVgrow(repairDetailsContainer, Priority.ALWAYS);

        root.getChildren().addAll(statsCardsContainer, repairDetailsContainer);
    }

    private RepairStatusSummaryCard createSummaryCard() {
        RepairStatusSummaryCard repairStatusSummaryCard = new RepairStatusSummaryCard(
                "Repair Status Summary",
                "This month",
                repairStatuses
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

    private void getRecentRepairs() {
        Result<List<RepairRecord>> result = AppServices.getInstance().getRepairRecordService().find(null, List.of(), 0, 20);
        if (result.isError()) {
            root.fireEvent(new NotificationEvent(new Notification("Error", "Failed to fetch recent repairs: " + result.message(), AlertMessage.Type.ERROR)));
        }
        recentRepairsList.setAll(result.data());
    }

    private void getSummaryStats() {
        Result<RepairStats> result = AppServices.getInstance().getDashboardService().getSummaryRepairStats();
        if (result.isError() || result.data() == null) {
            root.fireEvent(new NotificationEvent(new Notification("Error", "Failed to fetch repair summary statistics: " + result.message(), AlertMessage.Type.ERROR)));
            return;
        }
        mapRepairStatsToSummaryCard(result.data());
    }

    private void mapRepairStatsToSummaryCard(RepairStats stats) {
        repairStatuses.setAll(List.of(
                new RepairStatusSummaryCard.Status("Received", (int) stats.receivedRepairs(), RepairStatusSummaryCard.Accent.AMBER),
                new RepairStatusSummaryCard.Status("Diagnosing", (int) stats.diagnosingRepairs(), RepairStatusSummaryCard.Accent.YELLOW),
                new RepairStatusSummaryCard.Status("In Progress", (int) stats.inProgressRepairs(), RepairStatusSummaryCard.Accent.BLUE),
                new RepairStatusSummaryCard.Status("Ready", (int) stats.readyForCollectionRepairs(), RepairStatusSummaryCard.Accent.GREEN)
        ));
    }

    private DashboardStats getDashboardStats() {
        Result<DashboardStats> result = AppServices.getInstance().getDashboardService().getStats();
        if (result.isError() || result.data() == null) {
            root.fireEvent(new NotificationEvent(new Notification("Error", "Failed to fetch dashboard statistics: " + result.message(), AlertMessage.Type.ERROR)));
            return new DashboardStats(0, 0, 0, 0, BigDecimal.ZERO, 0, BigDecimal.ZERO, BigDecimal.ZERO);
        }
        return result.data();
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

}