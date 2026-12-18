package io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.Launcher;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairStatusCode;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import lombok.Getter;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

public class RepairStatusSummaryCard extends VBox {

    private static final List<Status> EMPTY_STATE_STATUSES = List.of(
            new Status(RepairStatusCode.RECEIVED.displayName(), 0, Accent.AMBER),
            new Status(RepairStatusCode.DIAGNOSING.displayName(), 0, Accent.YELLOW),
            new Status(RepairStatusCode.IN_PROGRESS.displayName(), 0, Accent.BLUE),
            new Status(RepairStatusCode.READY_FOR_COLLECTION.displayName(), 0, Accent.GREEN)
    );

    @FXML
    private Label titleLabel;
    @FXML
    private Label periodLabel;
    @FXML
    private Label totalLabel;
    @FXML
    private PieChart pieChart;
    @FXML
    private VBox statusRows;
    @FXML
    private Button reportButton;

    @Getter
    private final ObservableList<Status> statuses;

    public RepairStatusSummaryCard(String title, String period, ObservableList<Status> statuses) {
        this.statuses = Objects.requireNonNull(statuses);
        FXMLLoader fxmlLoader = new FXMLLoader(Launcher.class.getResource("view/component/repair-status-summary-card-view.fxml"));
        fxmlLoader.setRoot(this);
        fxmlLoader.setController(this);

        try {
            fxmlLoader.load();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load RepairStatusSummaryCard FXML.", e);
        }

        setTitle(title);
        setPeriod(period);
        renderSummary();
    }

    @FXML
    private void initialize() {
        pieChart.setLegendVisible(false);
        pieChart.setLabelsVisible(false);
        pieChart.setAnimated(false);
        pieChart.setStartAngle(90);
        statuses.addListener((ListChangeListener<Status>) change -> renderSummary());
    }

    public String getTitle() {
        return titleLabel.getText();
    }

    public void setTitle(String title) {
        titleLabel.setText(Objects.requireNonNull(title));
    }

    public String getPeriod() {
        return periodLabel.getText();
    }

    public void setPeriod(String period) {
        periodLabel.setText(Objects.requireNonNull(period));
    }

    public long getTotalCount() {
        return statuses.stream().mapToLong(Status::count).sum();
    }

    public void setStatuses(List<Status> statuses) {
        this.statuses.setAll(Objects.requireNonNull(statuses));
    }

    private void renderSummary() {
        long total = getTotalCount();
        totalLabel.setText(Long.toString(total));
        renderChart();
        renderStatusRows();
    }

    public void setOnReportAction(Runnable action) {
        reportButton.setOnAction(action == null ? null : event -> action.run());
    }

    private void renderChart() {
        var chartData = FXCollections.<PieChart.Data>observableArrayList();

        for (Status status : statuses) {
            if (status.count() <= 0) {
                continue;
            }

            PieChart.Data data = new PieChart.Data(status.label(), status.count());
            String styleClass = "repair-status-summary-card-slice-" + status.accent().styleName;
            data.nodeProperty().addListener((observable, oldNode, newNode) -> {
                if (newNode != null) {
                    newNode.getStyleClass().add(styleClass);
                }
            });

            chartData.add(data);
        }

        pieChart.setData(chartData);
    }

    private void renderStatusRows() {
        statusRows.getChildren().clear();
        List<Status> displayedStatuses = statuses.isEmpty() ? EMPTY_STATE_STATUSES : statuses;
        for (Status status : displayedStatuses) {
            Region dot = new Region();
            dot.getStyleClass().addAll("repair-status-summary-card-status-dot", "repair-status-summary-card-dot-" + status.accent().styleName);

            Label label = new Label(status.label());
            label.getStyleClass().add("repair-status-summary-card-status-label");
            HBox.setHgrow(label, Priority.ALWAYS);

            Label count = new Label(Integer.toString(status.count()));
            count.getStyleClass().add("repair-status-summary-card-status-count");

            HBox row = new HBox(dot, label, count);
            row.getStyleClass().add("repair-status-summary-card-status-row");
            row.setAlignment(Pos.CENTER_LEFT);
            statusRows.getChildren().add(row);
        }
    }

    public enum Accent {
        BLUE("blue"),
        AMBER("amber"),
        YELLOW("yellow"),
        GREEN("green");

        private final String styleName;

        Accent(String styleName) {
            this.styleName = styleName;
        }
    }

    public record Status(String label, int count, Accent accent) {
        public Status {
            Objects.requireNonNull(label);
            Objects.requireNonNull(accent);
            if (count < 0) {
                throw new IllegalArgumentException("Status count cannot be negative");
            }
        }
    }
}