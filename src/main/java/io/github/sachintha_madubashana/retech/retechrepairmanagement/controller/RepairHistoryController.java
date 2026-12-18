package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.ContentDialogEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NotificationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Notification;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairRecord;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairStatus;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairStatusCode;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.AppServices;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.RepairRecordService;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.*;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.Pagination;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataColumn;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataTable;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import lombok.extern.slf4j.Slf4j;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Slf4j
public class RepairHistoryController {

    private static final int PAGE_SIZE = 10;
    private static final String ALL_STATUSES = "All final statuses";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    private final RepairRecordService repairService = AppServices.getInstance().getRepairRecordService();
    private final ObservableList<RepairRecord> repairHistory = FXCollections.observableArrayList();

    @FXML
    private VBox root;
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
    @FXML
    private Button applyFilter;

    private Pagination pagination;
    private Label paginationLabel;
    private boolean isRepairHistoryLoading = false;

    @FXML
    private void initialize() {
        finalStatusFilter.getItems().setAll(
                ALL_STATUSES,
                RepairStatusCode.COLLECTED.displayName(),
                RepairStatusCode.CANCELLED.displayName()
        );
        finalStatusFilter.setValue(ALL_STATUSES);

        generateRepairTable();
        loadRepairHistory();

        initializeListeners();
    }

    private void initializeListeners() {
        searchField.setOnInputChange((obs, oldValue, newValue) -> {
            loadRepairHistory();
        });

        applyFilter.setOnAction(_ -> filterRepairs());
    }

    // Creates the repair history table and sets up the pagination
    private void generateRepairTable() {
        DataTable<RepairRecord> table;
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

        table.setItems(repairHistory);

        pagination = new Pagination();
        pagination.setMaxVisiblePages(3);
        pagination.currentPageProperty().addListener((observable, oldPage, newPage) -> loadRepairHistory());

        paginationLabel = new Label();
        paginationLabel.getStyleClass().add("text-caption");
        paginationLabel.setAlignment(Pos.CENTER_LEFT);
        paginationLabel.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(paginationLabel, Priority.ALWAYS);

        paginationLabel.setText("Showing %d-%d of %d repairs".formatted(1, 5, 10));

        HBox paginationContainer = new HBox();
        paginationContainer.setAlignment(Pos.CENTER);
        paginationContainer.getChildren().addAll(paginationLabel, pagination);

        VBox.setVgrow(table, Priority.ALWAYS);
        repairTablePanel.setFillWidth(true);
        repairTablePanel.getChildren().setAll(table, paginationContainer);
    }
    
    private void filterRepairs() {
        if (pagination.getCurrentPage() == 1) {
            loadRepairHistory();
        } else {
            pagination.setCurrentPage(1);
        }
    }

    private void loadRepairHistory() {
        if (isRepairHistoryLoading) return;
        isRepairHistoryLoading = true;
        final int pageIndex = pagination.getCurrentPage() - 1;
        Task<RepairHistoryResult> task = getHistoryResultTask(pageIndex);

        task.setOnSucceeded(event -> {
            isRepairHistoryLoading = false;
            RepairHistoryResult result = task.getValue();
            if (result == null) {
                showErrorNotification("Failed to load repair history.");
                return;
            }

            repairHistory.setAll(result.records);

            int firstRecordIndex = pageIndex * PAGE_SIZE + 1;
            int lastRecordIndex = firstRecordIndex + result.records.size() - 1;
            pagination.setPageCount((int) Math.ceil((double) result.totalRecords / PAGE_SIZE));

            paginationLabel.setText("Showing %d-%d of %d repairs".formatted(firstRecordIndex, lastRecordIndex, result.totalRecords));
        });

        task.setOnFailed(event -> {
            isRepairHistoryLoading = false;
            log.error("Failed to load repair history.", task.getException());
            paginationLabel.setText("Failed to load customers.");
            showErrorNotification("Failed to load repair history.");
        });

        Thread thread = new Thread(task, "load-repair-history-thread");
        thread.setDaemon(true);
        thread.start();

    }

    // Creates async task to fetch repair history results
    private Task<RepairHistoryResult> getHistoryResultTask(int pageIndex) {
        LocalDate fromDate = fromDateField.getDateValue();
        LocalDate toDate = toDateField.getDateValue();
        String searchQuery = searchField.getInputValue().trim();

        return new Task<>() {
            @Override
            protected RepairHistoryResult call() {
                Result<Long> total = repairService.getTotalCount(searchQuery, getSelectedRepairStatuses(), fromDate, toDate);
                Result<List<RepairRecord>> items = repairService.find(searchQuery, getSelectedRepairStatuses(), fromDate, toDate, pageIndex, PAGE_SIZE);

                if (total.isError()) {
                    showErrorNotification(total.message());
                    return null;
                }

                if (items.isError()) {
                    showErrorNotification(items.message());
                    return null;
                }
                return new RepairHistoryResult(items.data(), Math.toIntExact(total.data()));
            }
        };
    }

    // Creates a cell factory for the repair action column
    private TableCell<RepairRecord, RepairRecord> repairActionCell(TableColumn<RepairRecord, RepairRecord> column) {
        return new TableCell<>() {
            private final Button viewButton = new Button();

            {
                FontIcon eyeIcon = new FontIcon(Feather.EYE);
                eyeIcon.setIconSize(16);
                viewButton.setGraphic(eyeIcon);
                viewButton.getStyleClass().addAll("button-icon", "button-icon-sm", "button-outline");
                viewButton.setFocusTraversable(false);

                Tooltip tooltip = new Tooltip("View repair");
                tooltip.setShowDelay(Duration.millis(500));
                viewButton.setTooltip(tooltip);
            }

            @Override
            protected void updateItem(RepairRecord repair, boolean empty) {
                super.updateItem(repair, empty);
                if (empty || repair == null) {
                    setGraphic(null);
                    return;
                }
                setGraphic(viewButton);
                viewButton.setOnAction(_ -> showRepairDetails(repair));
            }
        };
    }

    private List<RepairStatus> getSelectedRepairStatuses() {
        String selectedStatus = finalStatusFilter.getValue();
        if (ALL_STATUSES.equals(selectedStatus)) {
            return List.of(RepairStatusCode.COLLECTED.toRepairStatus(), RepairStatusCode.CANCELLED.toRepairStatus());
        }
        return List.of(new RepairStatus(selectedStatus));
    }

    // Displays the repair details in a dialog
    private void showRepairDetails(RepairRecord repair) {
        RepairDetail repairDetail = new RepairDetail();
        repairDetail.setRepairNumber(repair.getId() == null ? "—" : "REP" + repair.getId());
        repairDetail.setDeviceName(String.join(" ",
                Objects.toString(repair.getBrand(), ""),
                Objects.toString(repair.getModel(), "")
        ).trim());

        String customerName = repair.getCustomer() == null
                ? "—"
                : Objects.toString(repair.getCustomer().getName(), "—");
        String customerPhone = repair.getCustomer() == null
                ? ""
                : Objects.toString(repair.getCustomer().getPhone(), "");
        repairDetail.setCustomerDetails(customerPhone.isBlank()
                ? customerName
                : customerName + " • " + customerPhone);
        repairDetail.setReportedFault(repair.getReportedFault());

        String status = repair.getRepairStatus() == null
                ? "—"
                : Objects.toString(repair.getRepairStatus().getStatus(), "—");
        repairDetail.setEditableDetails(
                repair.getDiagnosis(),
                repair.getTechnicianNotes(),
                Objects.toString(repair.getFinalServiceCharge(), ""),
                status
        );
        repairDetail.setReadOnly(true);

        root.fireEvent(new ContentDialogEvent(repairDetail));
    }

    // Helper methods
    private void showErrorNotification(String message) {
        Runnable fireNotification = () -> root.fireEvent(new NotificationEvent(new Notification("Error", message, AlertMessage.Type.ERROR)));

        if (Platform.isFxApplicationThread()) {
            fireNotification.run();
        } else {
            Platform.runLater(fireNotification);
        }
    }

    private String formatDate(LocalDate date) {
        return date == null ? "—" : DATE_FORMAT.format(date);
    }

    private String formatRepairId(RepairRecord repair) {
        return repair.getId() == null ? "—" : "REP" + repair.getId();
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
        return repair.getRepairStatus() == null ? "—" : Objects.toString(repair.getRepairStatus().getStatus(), "—");
    }

    // Holds the result of repair records and the total number of repair records
    private record RepairHistoryResult(List<RepairRecord> records, int totalRecords) {
    }
}