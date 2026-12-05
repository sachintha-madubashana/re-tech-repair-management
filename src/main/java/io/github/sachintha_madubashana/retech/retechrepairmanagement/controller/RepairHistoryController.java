package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Customer;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.DeviceType;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairRecord;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairStatus;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.DropdownSelect;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.InputField;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.Pagination;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataColumn;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataTable;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class RepairHistoryController {

    private static final int PAGE_SIZE = 5;
    private static final String ALL_STATUSES = "All final statuses";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    private final List<RepairRecord> repairHistory = List.of(
            createRepairRecord(1020, "Tablet", "Apple", "iPad Air", "Anura Bandara", LocalDate.of(2025, 6, 9), LocalDate.of(2025, 6, 12), "Collected", "15850"),
            createRepairRecord(1018, "Laptop", "Lenovo", "IdeaPad 3", "Sachini Dias", LocalDate.of(2025, 6, 5), LocalDate.of(2025, 6, 10), "Collected", "22400"),
            createRepairRecord(1017, "Phone", "Google", "Pixel 7", "Ruwan Wickrama", LocalDate.of(2025, 6, 4), LocalDate.of(2025, 6, 8), "Cancelled", null),
            createRepairRecord(1016, "Laptop", "Apple", "MacBook Air M1", "Fathima Nuzra", LocalDate.of(2025, 6, 1), LocalDate.of(2025, 6, 6), "Collected", "34750"),
            createRepairRecord(1015, "Phone", "OnePlus", "10 Pro", "Dinuka Senanayake", LocalDate.of(2025, 5, 28), LocalDate.of(2025, 6, 3), "Collected", "18900")
    );

    @FXML
    private VBox repairTablePanel;

    @FXML
    private InputField searchField;

    @FXML
    private InputField fromDateField;

    @FXML
    private InputField toDateField;

    @FXML
    private DropdownSelect<String> finalStatusFilter;

    private DataTable<RepairRecord> table;
    private Pagination pagination;
    private Label paginationLabel;

    private static RepairRecord createRepairRecord(int id, String deviceType, String brand, String model, String customerName, LocalDate receivedDate, LocalDate estimatedCompletionDate, String status, String finalCharge) {
        return new RepairRecord(
                id,
                new Customer(id, customerName, null, null, null),
                null,
                new DeviceType(1, deviceType),
                brand,
                model,
                null,
                null,
                null,
                null,
                null,
                receivedDate,
                estimatedCompletionDate,
                null,
                finalCharge == null ? null : new BigDecimal(finalCharge),
                new RepairStatus(1, status)
        );
    }

    @FXML
    private void initialize() {
        finalStatusFilter.getItems().setAll(ALL_STATUSES, "Collected", "Cancelled");
        finalStatusFilter.setValue(ALL_STATUSES);

        generateRepairTable();
    }

    @FXML
    private void applyFilters() {

        //TODO: add filter logic and set pagination

    }

    private void generateRepairTable() {
        table = new DataTable<>();
        table.setMinHeight(300);
        table.setMaxHeight(Double.MAX_VALUE);

        table.addColumns(
                DataColumn.of("REPAIR ID", this::formatRepairId).width(100).minWidth(88),
                DataColumn.of("DEVICE", this::getDeviceName).width(150).minWidth(115),
                DataColumn.of("CUSTOMER", this::getCustomerName).width(150).minWidth(120),
                DataColumn.<RepairRecord, String>of("RECEIVED", repair -> formatDate(repair.getReceivedDate())).width(115).minWidth(105),
                DataColumn.<RepairRecord, String>of("EST. COMPLETION", repair -> formatDate(repair.getEstimatedCompletionDate())).width(120).minWidth(108),
                DataColumn.of("Technician", this::getTechnician).width(125).minWidth(108),
                DataColumn.of("FINAL STATUS", this::getStatusName).width(125).minWidth(108),
                DataColumn.actions("ACTION", this::repairActionCell).width(62).minWidth(56)
        );

        table.setItems(FXCollections.observableArrayList(repairHistory));

        pagination = new Pagination();
        pagination.setMaxVisiblePages(3);
        pagination.currentPageProperty().addListener((observable, oldPage, newPage) -> loadCurrentPage());

        paginationLabel = new Label();
        paginationLabel.getStyleClass().add("text-caption");
        paginationLabel.setAlignment(Pos.CENTER_LEFT);
        paginationLabel.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(paginationLabel, Priority.ALWAYS);

        HBox paginationContainer = new HBox();
        paginationContainer.setAlignment(Pos.CENTER);
        paginationContainer.getChildren().addAll(paginationLabel, pagination);

        VBox.setVgrow(table, Priority.ALWAYS);
        repairTablePanel.setFillWidth(true);
        repairTablePanel.getChildren().setAll(table, paginationContainer);
    }

    private void loadCurrentPage() {
        //TODO: add search with pagination logic
    }

    private TableCell<RepairRecord, RepairRecord> repairActionCell(TableColumn<RepairRecord, RepairRecord> column) {
        return new TableCell<>() {
            private final Button viewButton = new Button();

            {
                FontIcon eyeIcon = new FontIcon(Feather.EYE);
                eyeIcon.setIconSize(16);
                viewButton.setGraphic(eyeIcon);
                viewButton.getStyleClass().addAll("button-icon", "button-icon-sm", "button-outline");
                viewButton.setFocusTraversable(false);
                viewButton.setTooltip(new Tooltip("View repair"));
            }

            @Override
            protected void updateItem(RepairRecord repair, boolean empty) {
                super.updateItem(repair, empty);
                setGraphic(empty || repair == null ? null : viewButton);
            }
        };
    }

    private String formatDate(LocalDate date) {
        return date == null ? "—" : DATE_FORMAT.format(date);
    }

    private String formatRepairId(RepairRecord repair) {
        return repair.getId() == null ? "—" : "REP-" + repair.getId();
    }

    private String getDeviceName(RepairRecord repair) {
        return String.join(" ",
                Objects.toString(repair.getBrand(), ""),
                Objects.toString(repair.getModel(), "")
        ).trim();
    }

    private String getTechnician(RepairRecord repair) {
        return repair.getTechnician() == null ? "—" : Objects.toString(repair.getTechnician().getName(), "—");
    }

    private String getCustomerName(RepairRecord repair) {
        return repair.getCustomer() == null ? "—" : Objects.toString(repair.getCustomer().getName(), "—");
    }

    private String getStatusName(RepairRecord repair) {
        return repair.getRepairStatusId() == null ? "—" : Objects.toString(repair.getRepairStatusId().getName(), "—");
    }
}