package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.InputField;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.ScrollableList;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.StatsCard;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReportsController {

    @FXML
    private InputField fromDateField;

    @FXML
    private InputField toDateField;

    @FXML
    private HBox statsCardContainer;

    @FXML
    private HBox reportContentContainer;

    @FXML
    private void initialize() {
        fromDateField.setDateValue(LocalDate.now(ZoneId.systemDefault()).minusMonths(1));
        toDateField.setDateValue(LocalDate.now(ZoneId.systemDefault()));
        createStatsCards();
        createReportContent();
    }

    private void createStatsCards() {
        StatsCard totalRevenueCard = new StatsCard("", "LKR 1,284,500", "TOTAL REVENUE", "Up 18.4% from last period");
        StatsCard repairsCompletedCard = new StatsCard("", "61", "REPAIRS COMPLETED", "Average 2.8 days turnaround");
        StatsCard averageInvoiceCard = new StatsCard("", "LKR 21,057", "AVG. INVOICE VALUE", "Across 61 paid invoices");

        List.of(totalRevenueCard, repairsCompletedCard, averageInvoiceCard).forEach(card -> {
            card.getStyleClass().add("reports-stats-card");
            HBox.setHgrow(card, Priority.ALWAYS);
        });

        statsCardContainer.getChildren().setAll(totalRevenueCard, repairsCompletedCard, averageInvoiceCard);
    }

    private void createReportContent() {
        VBox chartPanel = generateChart();
        VBox lowStockPanel = createLowStockAlerts();

        HBox.setHgrow(chartPanel, Priority.ALWAYS);
        HBox.setHgrow(lowStockPanel, Priority.NEVER);
        VBox.setVgrow(chartPanel, Priority.ALWAYS);
        VBox.setVgrow(lowStockPanel, Priority.ALWAYS);
        reportContentContainer.getChildren().setAll(chartPanel, lowStockPanel);
    }

    private VBox generateChart() {
        Label title = new Label("Repair Counts by Status");
        title.getStyleClass().add("reports-panel-title");

        Label period = new Label(fromDateField.getDateValue() + "–" + toDateField.getDateValue());
        period.getStyleClass().add("reports-chart-period");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(title, spacer, period);
        header.getStyleClass().add("reports-panel-header");
        header.setAlignment(Pos.CENTER_LEFT);

        CategoryAxis statusAxis = new CategoryAxis();
        NumberAxis countAxis = new NumberAxis(0, 80, 20);
        countAxis.setForceZeroInRange(true);

        BarChart<String, Number> chart = new BarChart<>(statusAxis, countAxis);
        chart.setAnimated(false);
        chart.setLegendVisible(false);
        chart.setCategoryGap(32);
        chart.setBarGap(0);
        chart.setAlternativeColumnFillVisible(false);
        chart.setAlternativeRowFillVisible(false);
        chart.setVerticalGridLinesVisible(false);
        chart.setHorizontalGridLinesVisible(true);
        chart.setMinHeight(260);
        chart.getStyleClass().add("reports-chart");

        XYChart.Series<String, Number> repairCounts = new XYChart.Series<>();
        List.of(
                new RepairCount("Received", 18, "received"),
                new RepairCount("Diagnosing", 26, "diagnosing"),
                new RepairCount("In Progress", 47, "in-progress"),
                new RepairCount("Ready", 34, "ready"),
                new RepairCount("Collected", 61, "collected"),
                new RepairCount("Cancelled", 9, "cancelled")
        ).forEach(repairCount -> {
            XYChart.Data<String, Number> data = new XYChart.Data<>(repairCount.status(), repairCount.count());
            String barFill = getBarFill(repairCount.styleName());
            data.nodeProperty().addListener((observable, oldNode, newNode) -> {
                if (newNode != null) {
                    newNode.setStyle("-fx-bar-fill: " + barFill + "; -fx-background-color: " + barFill + ";");
                }
            });
            repairCounts.getData().add(data);
        });
        chart.getData().add(repairCounts);

        VBox panel = new VBox(header, chart);
        panel.getStyleClass().add("reports-panel");
        VBox.setVgrow(chart, Priority.ALWAYS);
        return panel;
    }

    private String getBarFill(String styleName) {
        return switch (styleName) {
            case "received" -> "derive(-fx-destructive, 40%)";
            case "diagnosing" -> "-fx-warning";
            case "in-progress" -> "-fx-info";
            case "ready" -> "-fx-success";
            case "collected" -> "derive(-fx-success, 40%)";
            case "cancelled" -> "-fx-destructive";
            default -> "-fx-destructive";
        };
    }

    private VBox createLowStockAlerts() {
        ScrollableList<StockAlert> alerts = new ScrollableList<>(this::createStockAlertRow);
        alerts.getStyleClass().add("reports-low-stock-list");

        Button lowStockBadge = new Button("● Low Stock");
        alerts.setHeaderText("Low-Stock Alerts", lowStockBadge);
        alerts.setColumnHeader(createStockColumnHeader());
        alerts.addItems(FXCollections.observableArrayList(
                new StockAlert("Samsung EB-BS901 Battery", "PRT-040", 2, 5),
                new StockAlert("Laptop Cooling Fan 5V", "PRT-038", 3, 4)
        ));

        Button openSparePartsButton = new Button("Open Spare Parts");
        openSparePartsButton.getStyleClass().addAll("button", "button-secondary", "reports-open-spare-parts-button");
        openSparePartsButton.setMaxWidth(Double.MAX_VALUE);

        StackPane buttonContainer = new StackPane(openSparePartsButton);
        buttonContainer.getStyleClass().add("reports-open-spare-parts-container");
        buttonContainer.setAlignment(Pos.CENTER);

        VBox panel = new VBox(alerts, buttonContainer);
        panel.getStyleClass().add("reports-alerts-panel");
        panel.setMinWidth(310);
        panel.setPrefWidth(340);
        VBox.setVgrow(alerts, Priority.ALWAYS);
        return panel;
    }

    private HBox createStockColumnHeader() {
        Label partHeader = new Label("PART");
        partHeader.getStyleClass().add("reports-stock-column-label");
        partHeader.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(partHeader, Priority.ALWAYS);

        Label stockHeader = new Label("STOCK");
        stockHeader.getStyleClass().add("reports-stock-column-label");
        stockHeader.setMinWidth(44);
        stockHeader.setPrefWidth(44);

        Label reorderHeader = new Label("REORDER");
        reorderHeader.getStyleClass().add("reports-stock-column-label");
        reorderHeader.setMinWidth(62);
        reorderHeader.setPrefWidth(62);

        HBox columnHeader = new HBox(partHeader, stockHeader, reorderHeader);
        columnHeader.getStyleClass().add("reports-stock-column-header");
        columnHeader.setAlignment(Pos.CENTER_LEFT);
        return columnHeader;
    }

    private HBox createStockAlertRow(StockAlert alert) {
        Label partName = new Label(alert.partName());
        partName.getStyleClass().add("reports-stock-part-name");

        Label partCode = new Label(alert.partCode());
        partCode.getStyleClass().add("reports-stock-part-code");

        VBox partDetails = new VBox(3, partName, partCode);
        HBox.setHgrow(partDetails, Priority.ALWAYS);

        Label stock = new Label(Integer.toString(alert.stock()));
        stock.getStyleClass().addAll("reports-stock-value", "reports-stock-low");
        stock.setMinWidth(44);
        stock.setPrefWidth(44);

        Label reorderLevel = new Label(Integer.toString(alert.reorderLevel()));
        reorderLevel.getStyleClass().add("reports-stock-value");
        reorderLevel.setMinWidth(62);
        reorderLevel.setPrefWidth(62);

        HBox row = new HBox(partDetails, stock, reorderLevel);
        row.getStyleClass().add("reports-stock-alert-row");
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private record RepairCount(String status, int count, String styleName) {
    }

    private record StockAlert(String partName, String partCode, int stock, int reorderLevel) {
    }
}