package io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.row;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairRecord;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;

public class RecentRepairRow extends GridPane {

    private static final double[] COLUMN_WIDTHS = {11, 19, 36, 16, 18};
    private static final Insets CELL_MARGIN = new Insets(0, 6, 0, 6);

    public RecentRepairRow(RepairRecord repairRecord) {
        configureColumns(this);
        getStyleClass().add("recent-activity-row");

        Label repairCodeLabel = new Label(repairRecord.getId() == null ? "—" : "REP" + repairRecord.getId());
        repairCodeLabel.setWrapText(true);
        repairCodeLabel.getStyleClass().addAll("recent-activity-title", "recent-repair-id");

        Label customerLabel = new Label(repairRecord.getCustomer() == null ? "—" : valueOrDash(repairRecord.getCustomer().getName()));
        customerLabel.getStyleClass().add("recent-activity-title");
        Label contactLabel = new Label(repairRecord.getCustomer() == null ? "—" : valueOrDash(repairRecord.getCustomer().getPhone()));
        contactLabel.getStyleClass().add("recent-activity-details");
        VBox customerDetails = createDetails(customerLabel, contactLabel);

        Label deviceLabel = new Label((valueOrDash(repairRecord.getBrand()) + " " + valueOrDash(repairRecord.getModel())).trim());
        deviceLabel.getStyleClass().add("recent-activity-title");
        Label faultLabel = new Label(valueOrDash(repairRecord.getReportedFault()));
        faultLabel.getStyleClass().add("recent-activity-details");
        VBox deviceDetails = createDetails(deviceLabel, faultLabel);

        Label technicianLabel = new Label(repairRecord.getTechnician() == null ? "—" : valueOrDash(repairRecord.getTechnician().getName()));
        technicianLabel.getStyleClass().add("recent-activity-title");
        technicianLabel.setWrapText(true);
        technicianLabel.setMaxWidth(Double.MAX_VALUE);

        String status = repairRecord.getRepairStatus() == null ? "—" : valueOrDash(repairRecord.getRepairStatus().getStatus());
        Label statusLabel = new Label(status);
        statusLabel.getStyleClass().addAll("recent-activity-status", getStatusStyle(status));
        statusLabel.setWrapText(true);
        HBox statusCell = new HBox(statusLabel);
        statusCell.setAlignment(Pos.CENTER_RIGHT);
        statusCell.setMaxWidth(Double.MAX_VALUE);
        statusLabel.maxWidthProperty().bind(statusCell.widthProperty());

        addCell(this, repairCodeLabel, 0);
        addCell(this, customerDetails, 1);
        addCell(this, deviceDetails, 2);
        addCell(this, technicianLabel, 3);
        addCell(this, statusCell, 4, HPos.RIGHT);
    }

    public static GridPane createColumnHeader() {
        GridPane header = new GridPane();
        configureColumns(header);
        header.getStyleClass().add("recent-repair-column-header");

        String[] columnTitles = {"REPAIR ID", "CUSTOMER", "DEVICE", "TECHNICIAN", "STATUS"};
        for (int column = 0; column < columnTitles.length; column++) {
            Label label = new Label(columnTitles[column]);
            label.getStyleClass().add("recent-repair-column-title");
            if (column == columnTitles.length - 1) {
                label.setAlignment(Pos.CENTER_RIGHT);
            }
            addCell(header, label, column);
        }

        return header;
    }

    private static VBox createDetails(Label title, Label details) {
        title.setMaxWidth(Double.MAX_VALUE);
        details.setMaxWidth(Double.MAX_VALUE);
        VBox content = new VBox(5, title, details);
        content.setAlignment(Pos.CENTER_LEFT);
        return content;
    }

    private static void addCell(GridPane grid, Region content, int column) {
        addCell(grid, content, column, HPos.LEFT);
    }

    private static void addCell(GridPane grid, Region content, int column, HPos horizontalAlignment) {
        content.setMaxWidth(Double.MAX_VALUE);
        GridPane.setHgrow(content, Priority.ALWAYS);
        GridPane.setHalignment(content, horizontalAlignment);
        GridPane.setValignment(content, VPos.CENTER);
        GridPane.setMargin(content, CELL_MARGIN);
        grid.add(content, column, 0);
    }

    private static void configureColumns(GridPane grid) {
        grid.setMaxWidth(Double.MAX_VALUE);
        RowConstraints row = new RowConstraints();
        row.setVgrow(Priority.ALWAYS);
        row.setValignment(VPos.CENTER);
        grid.getRowConstraints().add(row);
        for (double width : COLUMN_WIDTHS) {
            ColumnConstraints column = new ColumnConstraints();
            column.setMinWidth(0);
            column.setPercentWidth(width);
            column.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().add(column);
        }
    }

    private static String getStatusStyle(String status) {
        if (status == null || status.isBlank()) {
            return "status-default";
        }

        return switch (status.trim().toUpperCase()) {
            case "IN PROGRESS" -> "status-info";
            case "DIAGNOSING", "RECEIVED", "PENDING" -> "status-warning";
            case "READY FOR COLLECTION", "COLLECTED", "COMPLETED" -> "status-success";
            case "REJECTED" -> "status-error";
            default -> "status-default";
        };
    }

    private static String valueOrDash(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }
}
