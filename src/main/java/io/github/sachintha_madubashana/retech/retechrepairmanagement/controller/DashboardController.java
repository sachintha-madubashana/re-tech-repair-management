package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NavigationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NotificationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.*;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.navigation.ScenesManager;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.AppServices;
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

import java.time.LocalDate;
import java.util.List;

public class DashboardController {

    @FXML
    private VBox root;

    private ObservableList<RepairRecord> recentRepairsList;

    @FXML
    public void initialize() {
        recentRepairsList = FXCollections.observableArrayList();
        getRecentRepairs();

        StatsCard totalCustomersCard = new StatsCard(Feather.USERS, "1,284", "Total Customers", "+8.2% this month");
        HBox.setHgrow(totalCustomersCard, Priority.ALWAYS);
        StatsCard pendingRepairsCard = new StatsCard(Feather.CLOCK, "38", "Active Repairs", "12 due this week");
        HBox.setHgrow(pendingRepairsCard, Priority.ALWAYS);
        StatsCard totalRepairsCard = new StatsCard(Feather.ACTIVITY, "12", "Ready for Collection", "LKR 184,500 value");
        HBox.setHgrow(totalRepairsCard, Priority.ALWAYS);
        StatsCard lowStockParts = new StatsCard(Feather.CHECK_CIRCLE, "6", "Low-Stock Parts", "Needs attention");
        HBox.setHgrow(lowStockParts, Priority.ALWAYS);
        StatsCard rejectedRepairsCard = new StatsCard(Feather.X_CIRCLE, "LKR 86,400", "Today's Revenue", "+12.5% vs yesterday");
        rejectedRepairsCard.setDestructive(true);
        HBox.setHgrow(rejectedRepairsCard, Priority.ALWAYS);

        HBox statsCardsContainer = new HBox(20, totalCustomersCard, totalRepairsCard, pendingRepairsCard, lowStockParts, rejectedRepairsCard);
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
                List.of(
                        new RepairStatusSummaryCard.Status("Received", 7, RepairStatusSummaryCard.Accent.AMBER),
                        new RepairStatusSummaryCard.Status("Diagnosing", 9, RepairStatusSummaryCard.Accent.YELLOW),
                        new RepairStatusSummaryCard.Status("In Progress", 22, RepairStatusSummaryCard.Accent.BLUE),
                        new RepairStatusSummaryCard.Status("Ready", 12, RepairStatusSummaryCard.Accent.GREEN)
                )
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
}