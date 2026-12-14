package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NavigationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NotificationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Notification;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.ReportStatusData;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.SpareParts;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.navigation.ScenesManager;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.AppServices;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.SparePartService;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.CurrencyFormater;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertMessage;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.InputField;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.ScrollableList;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.StatsCard;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.StringBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableNumberValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import javax.naming.Binding;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;

public class ReportsController {

    @FXML
    private VBox root;

    @FXML
    private InputField fromDateField;

    @FXML
    private InputField toDateField;

    @FXML
    private HBox statsCardContainer;

    @FXML
    private HBox reportContentContainer;

    @FXML
    private Button generateReportButton;

    private ObservableList<StockAlert> lowStockAlerts;

    private final SparePartService sparePartService = AppServices.getInstance().getSparePartService();

    private final ObjectProperty<ReportStatusData> statsData = new SimpleObjectProperty<>(new ReportStatusData(BigDecimal.ZERO, 0.0, 0, 0, BigDecimal.ZERO, 0));

    @FXML
    private void initialize() {
        lowStockAlerts = FXCollections.observableArrayList();
        loadLowStockAlerts();

        fromDateField.setDateValue(LocalDate.now(ZoneId.systemDefault()).minusMonths(1));
        toDateField.setDateValue(LocalDate.now(ZoneId.systemDefault()));

        loadStatsCardData();

        createStatsCards();
        createReportContent();

        generateReportButton.setOnAction(event -> {
            loadStatsCardData();
        });
    }

    private void createStatsCards() {
        StatsCard totalRevenueCard = new StatsCard("", "", "TOTAL REVENUE", "");

        totalRevenueCard.numberProperty().bind(Bindings.createStringBinding(() -> {
            BigDecimal totalRevenue = statsData.get().totalRevenue();
            return CurrencyFormater.formatAmount(totalRevenue != null ? totalRevenue : BigDecimal.valueOf(0));
        }, statsData));
        totalRevenueCard.descriptionProperty().bind(Bindings.createStringBinding(() -> {
            return "Up " + statsData.get().totalRevenuePercentage() + "% from last period";
        }, statsData));


        StatsCard repairsCompletedCard = new StatsCard("", "", "REPAIRS COMPLETED", "");
        repairsCompletedCard.numberProperty().bind(Bindings.createStringBinding(() -> Integer.toString(statsData.get().repairsCompleted()), statsData));
        repairsCompletedCard.descriptionProperty().bind(Bindings.createStringBinding(() -> "Average " + statsData.get().averageRepairsPerDay() + " days turnaround", statsData));

        StatsCard averageInvoiceCard = new StatsCard("", "", "AVG. INVOICE VALUE", "");
        averageInvoiceCard.numberProperty().bind(Bindings.createStringBinding(() -> {
            BigDecimal averageInvoiceValue = statsData.get().averageInvoiceValue();
            return CurrencyFormater.formatAmount(averageInvoiceValue != null ? averageInvoiceValue : BigDecimal.valueOf(0));
        }, statsData));
        averageInvoiceCard.descriptionProperty().bind(Bindings.createStringBinding(() -> "Across " + statsData.get().invoiceCount() + " paid invoices", statsData));

        List.of(totalRevenueCard, repairsCompletedCard, averageInvoiceCard).forEach(card -> {
            card.getStyleClass().add("reports-stats-card");
            HBox.setHgrow(card, Priority.ALWAYS);
        });

        statsCardContainer.getChildren().setAll(totalRevenueCard, repairsCompletedCard, averageInvoiceCard);
    }

    private void loadStatsCardData(){
        Task<ReportStatusData> loadStatsTask = new Task<>() {
            @Override
            protected ReportStatusData call() {
                Result<ReportStatusData> totalRevenue = AppServices.getInstance().getReportService().getReportStatsData(fromDateField.getDateValue(), toDateField.getDateValue());

                if(totalRevenue.isError() || totalRevenue.data() == null){
                    Platform.runLater(() -> {
                        root.fireEvent(new NotificationEvent(new Notification("Error", totalRevenue.message(), AlertMessage.Type.ERROR)));
                    });
                    return new ReportStatusData(BigDecimal.ZERO, 0.0, 0, 0, BigDecimal.ZERO, 0);
                }

                return totalRevenue.data();
            }
        };

        loadStatsTask.setOnSucceeded(event -> {
            statsData.set(loadStatsTask.getValue());

        });

        loadStatsTask.setOnFailed(event -> {
            root.fireEvent(new NotificationEvent(new Notification("Error", "Failed to load stats data.", AlertMessage.Type.ERROR)));
        });

        Thread loadThread = new Thread(loadStatsTask);
        loadThread.setDaemon(true);
        loadThread.start();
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
        alerts.setItems(lowStockAlerts);

        Button openSparePartsButton = new Button("Open Spare Parts");
        openSparePartsButton.getStyleClass().addAll("button", "button-secondary", "reports-open-spare-parts-button");
        openSparePartsButton.setMaxWidth(Double.MAX_VALUE);
        openSparePartsButton.setOnAction(event -> {
            root.fireEvent(new NavigationEvent(ScenesManager.SPARE_PARTS));
        });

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

    private void loadLowStockAlerts() {
        Task<List<StockAlert>> loadAlertsTask = new Task<>() {
            @Override
            protected List<StockAlert> call() {

                Result<List<SpareParts>> result =  sparePartService.findLowStockSpareParts();
                if(result.isError()){
                    root.fireEvent(new NotificationEvent(new Notification("Error", result.message(), AlertMessage.Type.ERROR)));
                    return Collections.emptyList();
                }

                return result.data().stream()
                        .map(sparePart -> new StockAlert(
                                sparePart.getName(),
                                sparePart.getId().toString(),
                                sparePart.getStockQuantity(),
                                sparePart.getReorderLevel()
                        ))
                        .toList();
            }
        };

        loadAlertsTask.setOnSucceeded(event -> {
            lowStockAlerts.setAll(loadAlertsTask.getValue());
        });

        loadAlertsTask.setOnFailed(event -> {
            root.fireEvent(new NotificationEvent(new Notification("Error", "Failed to load repair history.", AlertMessage.Type.ERROR)));
        });

        Thread loadThread = new Thread(loadAlertsTask);
        loadThread.setDaemon(true);
        loadThread.start();
    }

    private record RepairCount(String status, int count, String styleName) {}

    private record StockAlert(String partName, String partCode, int stock, int reorderLevel) {
    }
}