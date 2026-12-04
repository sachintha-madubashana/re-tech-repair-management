package io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.row;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairRecord;
import javafx.geometry.VPos;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;

public class RecentRepairRow extends GridPane {

    private static final double[] COLUMN_WIDTHS = {11, 19, 31, 16, 23};

    public RecentRepairRow(RepairRecord repairRecord) {
        configureColumns(this);
        getStyleClass().add("recent-activity-row");

        Label repairCodeLabel = new Label(repairRecord.getRepairCode().replaceFirst("-", "-\\n"));
        repairCodeLabel.setWrapText(true);
        repairCodeLabel.getStyleClass().addAll("recent-activity-title", "recent-repair-id");

        Label customerLabel = new Label(repairRecord.getCustomerName());
        customerLabel.getStyleClass().add("recent-activity-title");
        Label contactLabel = new Label(repairRecord.getCustomerContact());
        contactLabel.getStyleClass().add("recent-activity-details");
        VBox customerDetails = createDetails(customerLabel, contactLabel);

        Label deviceLabel = new Label(repairRecord.getDevice());
        deviceLabel.getStyleClass().add("recent-activity-title");
        Label faultLabel = new Label(repairRecord.getFaultDescription());
        faultLabel.getStyleClass().add("recent-activity-details");
        VBox deviceDetails = createDetails(deviceLabel, faultLabel);

        Label technicianLabel = new Label(repairRecord.getTechnician());
        technicianLabel.getStyleClass().add("recent-activity-title");

        Label statusLabel = new Label(repairRecord.getRepairStatus());
        statusLabel.getStyleClass().addAll("recent-activity-status", getStatusStyle(repairRecord.getRepairStatus()));

        add(repairCodeLabel, 0, 0);
        add(customerDetails, 1, 0);
        add(deviceDetails, 2, 0);
        add(technicianLabel, 3, 0);
        add(statusLabel, 4, 0);
    }

    public static GridPane createColumnHeader() {
        GridPane header = new GridPane();
        configureColumns(header);
        header.getStyleClass().add("recent-repair-column-header");

        String[] columnTitles = {"REPAIR ID", "CUSTOMER", "DEVICE", "TECHNICIAN", "STATUS"};
        for (int column = 0; column < columnTitles.length; column++) {
            Label label = new Label(columnTitles[column]);
            label.getStyleClass().add("recent-repair-column-title");
            header.add(label, column, 0);
        }

        return header;
    }

    private static VBox createDetails(Label title, Label details) {
        return new VBox(5, title, details);
    }

    private static void configureColumns(GridPane grid) {
        grid.setMaxWidth(Double.MAX_VALUE);
        RowConstraints row = new RowConstraints();
        row.setValignment(VPos.CENTER);
        grid.getRowConstraints().add(row);
        for (double width : COLUMN_WIDTHS) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(width);
            column.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().add(column);
        }
    }

    private String getStatusStyle(String status) {
        return switch (status.toUpperCase().trim()) {
            case "IN PROGRESS" -> "status-info";
            case "DIAGNOSING", "RECEIVED", "PENDING" -> "status-warning";
            case "READY FOR COLLECTION", "COLLECTED", "COMPLETED" -> "status-success";
            case "REJECTED" -> "status-error";
            default -> "status-default";
        };
    }
}
