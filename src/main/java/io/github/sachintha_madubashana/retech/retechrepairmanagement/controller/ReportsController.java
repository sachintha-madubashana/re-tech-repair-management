package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NavigationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NotificationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.*;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.navigation.ScenesManager;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.AppServices;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.RepairRecordService;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.ReportService;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.SparePartService;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.CurrencyFormater;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertMessage;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.InputField;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.ScrollableList;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.StatsCard;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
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
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

@Slf4j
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
    @FXML
    private Label period;

    private final ObservableList<StockAlert> lowStockAlerts = FXCollections.observableArrayList();
    private final SparePartService sparePartService = AppServices.getInstance().getSparePartService();
    private final ObjectProperty<ReportStatusData> statsData = new SimpleObjectProperty<>(new ReportStatusData(BigDecimal.ZERO, 0.0, 0, 0, BigDecimal.ZERO, 0));
    private final ReportService reportService = AppServices.getInstance().getReportService();
    private final RepairRecordService repairRecordService = AppServices.getInstance().getRepairRecordService();

    private BarChart<String, Number> chart;
    private Label noDataLabel;
    private long reportRequestId;
    private boolean isLoadingReport;
    private boolean isReportReloadPending;
    private int reportTasksRemaining;

    @FXML
    private void initialize() {
        loadLowStockAlerts();

        LocalDate today = LocalDate.now(ZoneId.systemDefault());
        fromDateField.setDateValue(today.minusMonths(1));
        toDateField.setDateValue(today);

        createStatsCards();
        createReportContent();

        generateReportButton.setOnAction(event -> generateReport());
        generateReport();
    }

    private void generateReport() {
        LocalDate from = fromDateField.getDateValue();
        LocalDate to = toDateField.getDateValue();
        if (from == null || to == null || to.isBefore(from)) {
            reportRequestId++;
            isReportReloadPending = false;
            showErrorNotification("Invalid date range", "Select a valid reporting period.");
            return;
        }

        if (isLoadingReport) {
            reportRequestId++;
            isReportReloadPending = true;
            period.setText(from + "–" + to);
            showChartMessage("Loading repair counts...");
            return;
        }

        long requestId = ++reportRequestId;
        isLoadingReport = true;
        reportTasksRemaining = 2;
        period.setText(from + "–" + to);
        showChartMessage("Loading repair counts...");
        loadStatsCardData(from, to, requestId);
        loadRepairCounts(from, to, requestId);
    }

    private void finishReportLoad() {
        reportTasksRemaining--;
        if (reportTasksRemaining > 0) {
            return;
        }

        isLoadingReport = false;
        if (isReportReloadPending) {
            isReportReloadPending = false;
            generateReport();
        }
    }

    private void createStatsCards() {
        StatsCard totalRevenueCard = new StatsCard("", "", "TOTAL REVENUE", "");

        totalRevenueCard.numberProperty().bind(Bindings.createStringBinding(() -> {
            BigDecimal totalRevenue = statsData.get().totalRevenue();
            return CurrencyFormater.formatAmount(totalRevenue != null ? totalRevenue : BigDecimal.valueOf(0));
        }, statsData));
        totalRevenueCard.descriptionProperty().bind(Bindings.createStringBinding(() -> {
            double revenueChange = statsData.get().totalRevenuePercentage();
            if (revenueChange > 0) {
                return "Up " + revenueChange + "% from last period";
            }
            if (revenueChange < 0) {
                return "Down " + Math.abs(revenueChange) + "% from last period";
            }
            return "No change from last period";
        }, statsData));


        StatsCard repairsCompletedCard = new StatsCard("", "", "REPAIRS COMPLETED", "");
        repairsCompletedCard.numberProperty().bind(Bindings.createStringBinding(() -> Integer.toString(statsData.get().repairsCompleted()), statsData));
        repairsCompletedCard.descriptionProperty().bind(Bindings.createStringBinding(() -> "Average " + statsData.get().averageRepairsPerDay() + " repairs per day", statsData));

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

    private void loadStatsCardData(LocalDate from, LocalDate to, long requestId) {
        Task<ReportStatusData> loadStatsTask = new Task<>() {
            @Override
            protected ReportStatusData call() {
                Result<ReportStatusData> result = reportService.getReportStatsData(from, to);
                if (result.isError() || result.data() == null) {
                    throw new IllegalStateException(Objects.toString(result.message(), "Failed to load report statistics."));
                }

                return result.data();
            }
        };

        loadStatsTask.setOnSucceeded(event -> {
            try {
                if (requestId == reportRequestId) {
                    statsData.set(loadStatsTask.getValue());
                }
            } finally {
                finishReportLoad();
            }
        });

        loadStatsTask.setOnFailed(event -> {
            Throwable exception = loadStatsTask.getException();
            log.error("Failed to load report statistics.", exception);
            try {
                if (requestId == reportRequestId) {
                    showErrorNotification("Error", exception == null ? "Failed to load report statistics." : exception.getMessage());
                }
            } finally {
                finishReportLoad();
            }
        });

        Thread loadThread = new Thread(loadStatsTask, "Load Report Stats Thread");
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

        period = new Label(fromDateField.getDateValue() + "–" + toDateField.getDateValue());
        period.getStyleClass().add("reports-chart-period");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(title, spacer, period);
        header.getStyleClass().add("reports-panel-header");
        header.setAlignment(Pos.CENTER_LEFT);

        CategoryAxis statusAxis = new CategoryAxis();
        NumberAxis countAxis = new NumberAxis();
        countAxis.setForceZeroInRange(true);

        chart = new BarChart<>(statusAxis, countAxis);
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

        noDataLabel = new Label("No data for selected period");
        noDataLabel.getStyleClass().add("reports-chart-no-data");
        chart.setVisible(false);
        chart.setManaged(false);
        StackPane chartContainer = new StackPane(chart, noDataLabel);
        chartContainer.setMinHeight(260);

        VBox panel = new VBox(header, chartContainer);
        panel.getStyleClass().add("reports-panel");
        VBox.setVgrow(chartContainer, Priority.ALWAYS);
        return panel;
    }

    private void loadRepairCounts(LocalDate from, LocalDate to, long requestId) {
        Task<List<RepairCount>> loadRepairCountsTask = new Task<>() {
            @Override
            protected List<RepairCount> call() {
                List<RepairStatus> statuses = Arrays.stream(RepairStatusCode.values())
                        .map(RepairStatusCode::toRepairStatus)
                        .toList();
                Result<Map<RepairStatus, Long>> result = repairRecordService.getRepairCountByStatuses(statuses, from, to);
                if (result.isError() || result.data() == null) {
                    throw new IllegalStateException(Objects.toString(result.message(), "Failed to load repair counts."));
                }

                Map<String, Long> countsByStatus = new HashMap<>();
                result.data().forEach((status, count) -> {
                    if (status != null && status.getStatus() != null) {
                        countsByStatus.put(status.getStatus().toLowerCase(Locale.ROOT), count);
                    }
                });
                return statuses.stream()
                        .map(status -> {
                            String statusName = status.getStatus();
                            long count = countsByStatus.getOrDefault(statusName.toLowerCase(Locale.ROOT), 0L);
                            return new RepairCount(statusName, count, statusName.toLowerCase(Locale.ROOT));
                        })
                        .toList();
            }
        };

        loadRepairCountsTask.setOnSucceeded(event -> {
            try {
                List<RepairCount> repairCounts = loadRepairCountsTask.getValue();
                if (repairCounts != null && requestId == reportRequestId) {
                    updateChartData(repairCounts);
                }
            } finally {
                finishReportLoad();
            }
        });

        loadRepairCountsTask.setOnFailed(event -> {
            Throwable exception = loadRepairCountsTask.getException();
            log.error("Failed to load repair counts for the report.", exception);
            try {
                if (requestId == reportRequestId) {
                    showErrorNotification("Error", exception == null ? "Failed to load repair counts." : exception.getMessage());
                    showChartMessage("Unable to load repair counts.");
                }
            } finally {
                finishReportLoad();
            }
        });

        Thread loadThread = new Thread(loadRepairCountsTask, "Load Repair Counts Thread");
        loadThread.setDaemon(true);
        loadThread.start();
    }

    private void updateChartData(List<RepairCount> repairCountsTableData) {
        if (chart == null) return;

        if (repairCountsTableData.stream().noneMatch(repairCount -> repairCount.count() > 0)) {
            showChartMessage("No data for selected period");
            return;
        }

        noDataLabel.setVisible(false);
        noDataLabel.setManaged(false);
        chart.setVisible(true);
        chart.setManaged(true);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (RepairCount repairCount : repairCountsTableData) {
            XYChart.Data<String, Number> data = new XYChart.Data<>(repairCount.status(), repairCount.count());
            data.nodeProperty().addListener((obs, oldNode, newNode) -> {
                if (newNode != null) {
                    newNode.getStyleClass().add("reports-chart-bar");
                    newNode.setStyle("-fx-bar-fill: " + getBarFill(repairCount.styleName()) + ";");
                }
            });
            series.getData().add(data);
        }

        chart.getData().setAll(series);
    }

    private void showChartMessage(String message) {
        if (chart == null || noDataLabel == null) return;

        chart.getData().clear();
        chart.setVisible(false);
        chart.setManaged(false);
        noDataLabel.setText(message);
        noDataLabel.setVisible(true);
        noDataLabel.setManaged(true);
    }

    private String getBarFill(String styleName) {
        return switch (styleName) {
            case "received" -> "derive(-fx-destructive, 40%)";
            case "diagnosing" -> "-fx-warning";
            case "in progress" -> "-fx-info";
            case "ready for collection" -> "-fx-success";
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

                Result<List<SpareParts>> result = sparePartService.findLowStockSpareParts();
                if (result.isError() || result.data() == null) {
                    throw new IllegalStateException(Objects.toString(result.message(), "Failed to load low-stock alerts."));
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
            Throwable exception = loadAlertsTask.getException();
            log.error("Failed to load low-stock alerts.", exception);
            showErrorNotification("Error", exception == null ? "Failed to load low-stock alerts." : exception.getMessage());
        });

        Thread loadThread = new Thread(loadAlertsTask, "Load Low Stock Alerts Thread");
        loadThread.setDaemon(true);
        loadThread.start();
    }

    private void showErrorNotification(String title, String message) {
        root.fireEvent(new NotificationEvent(new Notification(title, message, AlertMessage.Type.ERROR)));
    }

    // Holds the repair count data
    private record RepairCount(String status, long count, String styleName) {
    }

    // Holds the low-stock alert data
    private record StockAlert(String partName, String partCode, int stock, int reorderLevel) {
    }
}