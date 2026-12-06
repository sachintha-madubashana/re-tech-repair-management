package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Customer;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.DeviceType;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairRecord;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairStatus;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Technician;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.InputField;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.Pagination;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.RepairDetail;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataColumn;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataTable;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class RepairManagementController {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    private final List<RepairRecord> repairs = List.of(
            createRepairRecord(1024, "Kasun Perera", "Phone", "Apple", "iPhone 13 Pro", "D. Fernando", "In Progress", 12, 15, "Screen replacement"),
            createRepairRecord(1023, "Nethmi Silva", "Laptop", "Dell", "Inspiron 15", "A. Jayasinghe", "Diagnosing", 12, 16, "Laptop does not power on"),
            createRepairRecord(1022, "M. Rizwan", "Phone", "Samsung", "Galaxy S22", "D. Fernando", "Ready for Collection", 11, 14, "Battery replacement"),
            createRepairRecord(1021, "Tharushi Jayawardena", "Laptop", "Asus", "VivoBook 14", "S. Wijekoon", "Received", 11, 17, "Keyboard keys are unresponsive"),
            createRepairRecord(1020, "Anura Bandara", "Tablet", "Apple", "iPad Air", "A. Jayasinghe", "Collected", 9, 12, "Charging port repair"),
            createRepairRecord(1019, "Shalini De Mel", "Laptop", "HP", "Pavilion 15", "S. Wijekoon", "Cancelled", 8, 12, "Damaged display")
    );

    @FXML
    private HBox root;
    @FXML
    private VBox repairQueuePane;
    @FXML
    private Label pageTitle;
    @FXML
    private InputField searchField;
    @FXML
    private HBox statusFilters;
    @FXML
    private Button allFilterButton;
    @FXML
    private Button receivedFilterButton;
    @FXML
    private Button diagnosingFilterButton;
    @FXML
    private Button inProgressFilterButton;
    @FXML
    private Button readyForCollectionFilterButton;
    @FXML
    private Button collectedFilterButton;
    @FXML
    private Button cancelledFilterButton;
    @FXML
    private VBox repairDetailPanel;
    @FXML
    private RepairDetail repairDetail;

    private DataTable<RepairRecord> repairTable;

    private Pagination pagination;
    private Label paginationLabel;

    @FXML
    private void initialize() {
        repairTable = new DataTable<>();
        repairTable.setMinHeight(300.0);
        repairTable.addColumns(
                DataColumn.<RepairRecord, String>of("REPAIR", this::formatRepairId)
                        .width(125).minWidth(110).sortable(false).cellFactory(this::repairIdCell),
                DataColumn.<RepairRecord, String>of("CUSTOMER / DEVICE", this::getCustomerName)
                        .width(205).minWidth(170).sortable(false).cellFactory(this::customerDeviceCell),
                DataColumn.<RepairRecord, String>of("TECHNICIAN", this::getTechnicianName)
                        .width(135).minWidth(110).sortable(false),
                DataColumn.<RepairRecord, String>of("STATUS", this::getStatusName)
                        .width(155).minWidth(130).sortable(false).cellFactory(this::statusCell),
                DataColumn.<RepairRecord, String>of("DUE DATE", this::formatEstimatedCompletionDate)
                        .width(115).minWidth(100).sortable(false)
        );
        repairTable.setItems(FXCollections.observableArrayList(repairs));
        repairTable.setOnRowClick(this::showRepairDetails);
        repairDetail.setOnClose(this::hideRepairDetails);

        repairTable.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(repairTable, Priority.ALWAYS);
        repairQueuePane.setFillWidth(true);

        pagination = new Pagination();
        pagination.currentPageProperty().addListener((observable, oldPage, newPage) -> loadRepairs());


        paginationLabel = new Label();
        paginationLabel.setText("Showing %d-%d of %d repairs".formatted(1, 6, 6));
        paginationLabel.getStyleClass().add("text-caption");
        paginationLabel.setAlignment(Pos.CENTER_LEFT);
        paginationLabel.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(paginationLabel, Priority.ALWAYS);

        HBox paginationContainer = new HBox();
        paginationContainer.setAlignment(Pos.CENTER);
        paginationContainer.getChildren().addAll(paginationLabel, pagination);

        repairQueuePane.getChildren().addAll(repairTable, paginationContainer);
    }

    private void loadRepairs() {
    }

    private TableCell<RepairRecord, String> repairIdCell(TableColumn<RepairRecord, String> column) {
        return new TableCell<>() {
            private final VBox content = new VBox(4);
            private final Label repairId = new Label();
            private final Label receivedDate = new Label();

            {
                repairId.getStyleClass().addAll("text-label-sm", "text-semibold");
                receivedDate.getStyleClass().add("text-caption");
                content.getChildren().addAll(repairId, receivedDate);
            }

            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                RepairRecord repair = empty ? null : getTableRow().getItem();
                if (repair == null) {
                    setGraphic(null);
                } else {
                    repairId.setText(formatRepairId(repair));
                    receivedDate.setText(formatDate(repair.getReceivedDate()));
                    setGraphic(content);
                }
            }
        };
    }

    private TableCell<RepairRecord, String> customerDeviceCell(TableColumn<RepairRecord, String> column) {
        return new TableCell<>() {
            private final VBox content = new VBox(4);
            private final Label customerName = new Label();
            private final Label deviceName = new Label();

            {
                customerName.getStyleClass().addAll("text-label-sm", "text-semibold");
                deviceName.getStyleClass().add("text-caption");
                content.getChildren().addAll(customerName, deviceName);
            }

            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                RepairRecord repair = empty ? null : getTableRow().getItem();
                if (repair == null) {
                    setGraphic(null);
                } else {
                    customerName.setText(getCustomerName(repair));
                    deviceName.setText(getDeviceName(repair));
                    setGraphic(content);
                }
            }
        };
    }

    private TableCell<RepairRecord, String> statusCell(TableColumn<RepairRecord, String> column) {
        return new TableCell<>() {
            private final Label badge = new Label();

            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                    return;
                }

                badge.setText(status);
                badge.getStyleClass().setAll("text-label-sm");
                setGraphic(badge);
            }
        };
    }

    private void showRepairDetails(RepairRecord repair) {
        repairDetail.setRepairNumber(formatRepairId(repair));
        repairDetail.setDeviceName(getDeviceName(repair));
        repairDetail.setCustomerDetails(getCustomerName(repair));
        repairDetail.setReportedFault(repair.getReportedFault());
        repairDetail.setStatus(getStatusName(repair));
        repairDetailPanel.setVisible(true);
        repairDetailPanel.setManaged(true);
    }

    private String formatRepairId(RepairRecord repair) {
        return repair.getId() == null ? "—" : "REP-" + repair.getId();
    }

    private String getCustomerName(RepairRecord repair) {
        return repair.getCustomer() == null ? "—" : Objects.toString(repair.getCustomer().getName(), "—");
    }

    private String getDeviceName(RepairRecord repair) {
        return String.join(" ",
                Objects.toString(repair.getBrand(), ""),
                Objects.toString(repair.getModel(), "")
        ).trim();
    }

    private String getTechnicianName(RepairRecord repair) {
        return repair.getTechnician() == null ? "—" : Objects.toString(repair.getTechnician().getName(), "—");
    }

    private String getStatusName(RepairRecord repair) {
        return repair.getRepairStatusId() == null ? "—" : Objects.toString(repair.getRepairStatusId().getName(), "—");
    }

    private String formatEstimatedCompletionDate(RepairRecord repair) {
        return formatDate(repair.getEstimatedCompletionDate());
    }

    private String formatDate(LocalDate date) {
        return date == null ? "—" : DATE_FORMAT.format(date);
    }

    private static RepairRecord createRepairRecord(int id, String customerName, String deviceType, String brand, String model, String technicianName, String status, int receivedDay, int estimatedCompletionDay, String reportedFault) {
        return new RepairRecord(
                id,
                new Customer(id, customerName, null, null, null),
                null,
                new DeviceType(1, deviceType),
                brand,
                model,
                null,
                reportedFault,
                null,
                null,
                new Technician(1, technicianName),
                LocalDate.of(2025, 6, receivedDay),
                LocalDate.of(2025, 6, estimatedCompletionDay),
                null,
                null,
                new RepairStatus(1, status)
        );
    }

    private void hideRepairDetails() {
        repairDetailPanel.setVisible(false);
        repairDetailPanel.setManaged(false);
    }
}