package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NotificationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Notification;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairRecord;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairStatus;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairStatusCode;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.AppServices;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.RepairRecordService;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertMessage;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.InputField;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.Pagination;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.RepairDetail;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataColumn;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataTable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Slf4j
public class RepairManagementController {

    private static final int PAGE_SIZE = 10;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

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

    private final ObservableList<RepairRecord> repairRecords = FXCollections.observableArrayList();
    private final RepairRecordService repairService = AppServices.getInstance().getRepairRecordService();

    private DataTable<RepairRecord> repairTable;
    private Pagination pagination;
    private Label paginationLabel;

    private boolean isLoadingRepairs;
    private boolean isRepairReloadPending;
    private boolean isUpdatingRepair;

    private RepairStatus selectedRepairStatus;
    private RepairRecord selectedRepair;

    @FXML
    private void initialize() {
        generateTable();
        loadRepairs();
        initListener();
    }

    private void initListener() {
        searchField.setOnKeyPressed(event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
                filterRepairs();
            }
        });

        searchField.setOnInputChange((obs, oldValue, newValue) -> {
            filterRepairs();
        });

        allFilterButton.setOnAction(event -> {
            searchField.clear();
            selectedRepairStatus = null;
            loadRepairs();
        });

        receivedFilterButton.setOnAction(event -> {
            searchField.clear();
            selectedRepairStatus = RepairStatusCode.RECEIVED.toRepairStatus();
            loadRepairs();
        });

        diagnosingFilterButton.setOnAction(event -> {
            searchField.clear();
            selectedRepairStatus = RepairStatusCode.DIAGNOSING.toRepairStatus();
            loadRepairs();
        });

        inProgressFilterButton.setOnAction(event -> {
            searchField.clear();
            selectedRepairStatus = RepairStatusCode.IN_PROGRESS.toRepairStatus();
            loadRepairs();
        });

        readyForCollectionFilterButton.setOnAction(event -> {
            searchField.clear();
            selectedRepairStatus = RepairStatusCode.READY_FOR_COLLECTION.toRepairStatus();
            loadRepairs();
        });

        collectedFilterButton.setOnAction(event -> {
            searchField.clear();
            selectedRepairStatus = RepairStatusCode.COLLECTED.toRepairStatus();
            loadRepairs();
        });

        cancelledFilterButton.setOnAction(event -> {
            searchField.clear();
            selectedRepairStatus = RepairStatusCode.CANCELLED.toRepairStatus();
            loadRepairs();
        });

    }

    // Creates the repair table and pagination UI
    private void generateTable() {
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
        repairTable.setItems(repairRecords);
        repairTable.setOnRowClick(this::showRepairDetails);
        repairDetail.setOnSave(this::updateRepairDetails);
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

    // Repair filtering and loading methods
    private void filterRepairs() {
        if (pagination.getCurrentPage() == 1) {
            loadRepairs();
        } else {
            pagination.setCurrentPage(1);
        }
    }

    // Loads the repair page asynchronously
    private void loadRepairs() {
        buttonSelectorByStatus(selectedRepairStatus != null ? selectedRepairStatus : new RepairStatus("All"));
        hideRepairDetails();

        if (isLoadingRepairs) {
            isRepairReloadPending = true;
            return;
        }

        isLoadingRepairs = true;
        startRepairLoad();
    }

    // Starts the async task to load repairs
    private void startRepairLoad() {
        final int pageIndex = pagination.getCurrentPage() - 1;
        String searchQuery = searchField.getInputValue().trim();
        List<RepairStatus> statuses = selectedRepairStatus == null ? List.of() : List.of(selectedRepairStatus);

        Task<RepairPagerResult> loadRepairsTask = getLoadRepairsTask(searchQuery, statuses, pageIndex);

        loadRepairsTask.setOnSucceeded(event -> handleRepairLoadSucceeded(loadRepairsTask, pageIndex));
        loadRepairsTask.setOnFailed(event -> handleRepairLoadFailed(loadRepairsTask));

        Thread thread = new Thread(loadRepairsTask, "Load Repairs Thread");
        thread.setDaemon(true);
        thread.start();
    }

    // Handles the successful completion of the repair load task
    private void handleRepairLoadSucceeded(Task<RepairPagerResult> loadRepairsTask, int pageIndex) {
        if (startPendingRepairLoad()) {
            return;
        }

        RepairPagerResult result = loadRepairsTask.getValue();
        repairRecords.setAll(result.records());

        long firstRecordIndex = result.records().isEmpty() ? 0 : (long) pageIndex * PAGE_SIZE + 1;
        long lastRecordIndex = result.records().isEmpty() ? 0 : firstRecordIndex + result.records().size() - 1;

        long pageCount = result.totalRecords() == 0 ? 1 : (result.totalRecords() - 1) / PAGE_SIZE + 1;
        pagination.setPageCount((int) Math.min(pageCount, Integer.MAX_VALUE));

        paginationLabel.setText("Showing %d-%d of %d repairs".formatted(firstRecordIndex, lastRecordIndex, result.totalRecords()));
        finishRepairLoad();
    }

    // Handles the failure of the repair load task
    private void handleRepairLoadFailed(Task<RepairPagerResult> loadRepairsTask) {
        Throwable exception = loadRepairsTask.getException();
        log.error("Failed to load repair records.", exception);
        if (startPendingRepairLoad()) {
            return;
        }

        paginationLabel.setText("Failed to load repair records.");
        root.fireEvent(new NotificationEvent(new Notification(
                "Error",
                Objects.toString(exception == null ? null : exception.getMessage(), "Failed to load repair records."),
                AlertMessage.Type.ERROR
        )));
        finishRepairLoad();
    }

    private boolean startPendingRepairLoad() {
        if (!isRepairReloadPending) {
            return false;
        }

        isRepairReloadPending = false;
        startRepairLoad();
        return true;
    }

    private void finishRepairLoad() {
        if (startPendingRepairLoad()) {
            return;
        }

        isLoadingRepairs = false;
    }

    // Creates a task to load repairs asynchronously
    private Task<RepairPagerResult> getLoadRepairsTask(String searchQuery, List<RepairStatus> statuses, int pageIndex) {
        return new Task<>() {
            @Override
            protected RepairPagerResult call() {
                Result<Long> total = repairService.getTotalCount(searchQuery, statuses);
                if (total.isError() || total.data() == null) {
                    throw new IllegalStateException(Objects.toString(total.message(), "Failed to load repair count."));
                }

                Result<List<RepairRecord>> items = repairService.find(searchQuery, statuses, pageIndex, PAGE_SIZE);
                if (items.isError() || items.data() == null) {
                    throw new IllegalStateException(Objects.toString(items.message(), "Failed to load repair records."));
                }

                return new RepairPagerResult(items.data(), total.data());
            }
        };
    }

    // Displays the details of a selected repair record
    private void showRepairDetails(RepairRecord repair) {
        if (isUpdatingRepair) {
            return;
        }

        RepairRecord previousSelectedRepair = selectedRepair;
        selectedRepair = repair;

        if (previousSelectedRepair != null && previousSelectedRepair.equals(repair)) {
            hideRepairDetails();
            return;
        }
        repairDetail.setRepairNumber(formatRepairId(repair));
        repairDetail.setDeviceName(getDeviceName(repair));
        repairDetail.setCustomerDetails(getCustomerName(repair));
        repairDetail.setReportedFault(repair.getReportedFault());
        repairDetail.setEditableDetails(
                repair.getDiagnosis(),
                repair.getTechnicianNotes(),
                Objects.toString(repair.getFinalServiceCharge(), ""),
                getStatusName(repair)
        );
        repairDetailPanel.setVisible(true);
        repairDetailPanel.setManaged(true);
    }

    // Saves repair detail changes asynchronously
    private void updateRepairDetails() {
        if (selectedRepair == null || isUpdatingRepair) {
            return;
        }

        BigDecimal finalServiceCharge;
        String chargeText = repairDetail.getServiceCharge().trim();
        try {
            finalServiceCharge = chargeText.isEmpty() ? null : new BigDecimal(chargeText);
        } catch (NumberFormatException _) {
            showRepairUpdateNotification("Invalid service charge", AlertMessage.Type.ERROR);
            return;
        }

        String status = repairDetail.getSelectedStatus();
        if (status == null || status.isBlank()) {
            showRepairUpdateNotification("A repair status is required.", AlertMessage.Type.ERROR);
            return;
        }

        RepairRecord repairToUpdate = new RepairRecord(
                selectedRepair.getId(),
                selectedRepair.getCustomer(),
                selectedRepair.getCreatedBy(),
                selectedRepair.getDeviceType(),
                selectedRepair.getBrand(),
                selectedRepair.getModel(),
                selectedRepair.getSerialNumber(),
                selectedRepair.getReportedFault(),
                repairDetail.getDiagnosis(),
                repairDetail.getTechnicianNotes(),
                selectedRepair.getTechnician(),
                selectedRepair.getReceivedDate(),
                selectedRepair.getEstimatedCompletionDate(),
                selectedRepair.getEstimatedServiceCharge(),
                finalServiceCharge,
                new RepairStatus(status)
        );

        isUpdatingRepair = true;
        repairDetail.setDisable(true);
        Task<Result<RepairRecord>> updateTask = new Task<>() {
            @Override
            protected Result<RepairRecord> call() {
                return repairService.update(repairToUpdate);
            }
        };

        updateTask.setOnSucceeded(event -> {
            isUpdatingRepair = false;
            repairDetail.setDisable(false);
            Result<RepairRecord> result = updateTask.getValue();
            if (result == null || result.isError() || result.data() == null) {
                showRepairUpdateNotification(
                        result == null ? "Failed to update repair details." : result.message(),
                        AlertMessage.Type.ERROR
                );
                return;
            }

            showRepairUpdateNotification(result.message(), AlertMessage.Type.SUCCESS);
            loadRepairs();
        });

        updateTask.setOnFailed(event -> {
            isUpdatingRepair = false;
            repairDetail.setDisable(false);
            log.error("Failed to update repair details.", updateTask.getException());
            showRepairUpdateNotification(
                    "Failed to update repair details: " + Objects.toString(updateTask.getException().getMessage(), "Unknown error."),
                    AlertMessage.Type.ERROR
            );
        });

        Thread thread = new Thread(updateTask, "Update Repair Thread");
        thread.setDaemon(true);
        thread.start();
    }

    // Helper methods for formatting and displaying repair details
    private void showRepairUpdateNotification(String message, AlertMessage.Type type) {
        root.fireEvent(new NotificationEvent(new Notification("Repair Update", message, type)));
        hideRepairDetails();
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
        return repair.getRepairStatus() == null ? "—" : Objects.toString(repair.getRepairStatus().getStatus(), "—");
    }

    private String formatEstimatedCompletionDate(RepairRecord repair) {
        return formatDate(repair.getEstimatedCompletionDate());
    }

    private String formatDate(LocalDate date) {
        return date == null ? "—" : DATE_FORMAT.format(date);
    }

    private void hideRepairDetails() {
        selectedRepair = null;
        repairTable.clearSelection();
        repairDetailPanel.setVisible(false);
        repairDetailPanel.setManaged(false);
    }

    // Button selection methods for filtering repairs by status
    private void buttonSelectorByStatus(RepairStatus status) {
        resetButtonStyles(allFilterButton, receivedFilterButton, diagnosingFilterButton, inProgressFilterButton, readyForCollectionFilterButton, collectedFilterButton, cancelledFilterButton);
        switch (status.getStatus().toLowerCase(Locale.ROOT)) {
            case "received" -> selectButton(receivedFilterButton);
            case "diagnosing" -> selectButton(diagnosingFilterButton);
            case "in progress" -> selectButton(inProgressFilterButton);
            case "ready for collection" -> selectButton(readyForCollectionFilterButton);
            case "collected" -> selectButton(collectedFilterButton);
            case "cancelled" -> selectButton(cancelledFilterButton);
            default -> selectButton(allFilterButton);
        }
    }

    private void resetButtonStyles(Button... buttons) {
        for (Button button : buttons) {
            deselectButton(button);
        }
    }

    private void selectButton(Button button) {
        button.getStyleClass().clear();
        button.getStyleClass().addAll("button", "button-primary", "button-sm");
    }

    private void deselectButton(Button button) {
        button.getStyleClass().clear();
        button.getStyleClass().addAll("button", "button-secondary", "button-sm");
    }

    // Holds the result of records and the total number of records.
    private record RepairPagerResult(List<RepairRecord> records, long totalRecords) {
    }
}