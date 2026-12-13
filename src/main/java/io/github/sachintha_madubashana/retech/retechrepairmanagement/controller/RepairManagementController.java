package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NotificationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.*;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.AppServices;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.RepairRecordService;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.*;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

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

    private DataTable<RepairRecord> repairTable;

    private Pagination pagination;

    private Label paginationLabel;

    private ObservableList<RepairRecord> repairRecords;

    private boolean isLoadingRepairs = false;

    private RepairRecordService repairService;

    private RepairStatus selectedRepairStatus;

    private RepairRecord selectedRepair;

    @FXML
    private void initialize() {
        repairRecords = FXCollections.observableArrayList();
        repairService = AppServices.getInstance().getRepairRecordService();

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
            selectedRepairStatus = new RepairStatus("Received");
            loadRepairs();
        });

        diagnosingFilterButton.setOnAction(event -> {
            searchField.clear();
            selectedRepairStatus = new RepairStatus("Diagnosing");
            loadRepairs();
        });

        inProgressFilterButton.setOnAction(event -> {
            searchField.clear();
            selectedRepairStatus = new RepairStatus("In Progress");
            loadRepairs();
        });

        readyForCollectionFilterButton.setOnAction(event -> {
            searchField.clear();
            selectedRepairStatus = new RepairStatus("Ready for Collection");
            loadRepairs();
        });

        collectedFilterButton.setOnAction(event -> {
            searchField.clear();
            selectedRepairStatus = new RepairStatus("Collected");
            loadRepairs();
        });

        cancelledFilterButton.setOnAction(event -> {
            searchField.clear();
            selectedRepairStatus = new RepairStatus("Cancelled");
            loadRepairs();
        });

    }

    private void filterRepairs() {
        if (pagination.getCurrentPage() == 1) {
            loadRepairs();
        } else {
            pagination.setCurrentPage(1);
        }
    }

    private void loadRepairs() {
        if(isLoadingRepairs){
            return;
        }

        isLoadingRepairs = true;

        final int pageIndex = pagination.getCurrentPage() - 1;
        buttonSelectorByStatus(selectedRepairStatus != null ? selectedRepairStatus : new RepairStatus("All"));
        hideRepairDetails();
        Task<RepairPagerResult> loadRepairsTask = getLoadRepairsTask(pageIndex);

        loadRepairsTask.setOnSucceeded(event -> {
            isLoadingRepairs = false;
            RepairPagerResult records = loadRepairsTask.getValue();
            if(records == null){
                root.fireEvent(new NotificationEvent(new Notification("Error", "Failed to load repair records.", AlertMessage.Type.ERROR)));
                return;
            }

            repairRecords.setAll(records.records);

            int firstRecordIndex = pageIndex * PAGE_SIZE + 1;
            int lastRecordIndex = firstRecordIndex + records.records.size() - 1;

            pagination.setPageCount((int) Math.ceil((double) records.totalRecords / PAGE_SIZE));

            paginationLabel.setText("Showing %d-%d of %d repairs".formatted(firstRecordIndex, lastRecordIndex, records.totalRecords));
        });

        loadRepairsTask.setOnFailed(event -> {
            isLoadingRepairs = false;
            paginationLabel.setText("Failed to load customers.");
            root.fireEvent(new NotificationEvent(new Notification("Error", "Failed to load repair records.", AlertMessage.Type.ERROR)));
        });

        Thread thread = new Thread(loadRepairsTask, "load-repaires-task");
        thread.setDaemon(true);
        thread.start();
    }

    private Task<RepairPagerResult> getLoadRepairsTask(int pageIndex) {
        String searchQuery = searchField.getInputValue().trim();

        return new Task<>() {
            @Override
            protected RepairPagerResult call() {
                Result<Long> total = repairService.getTotalCount(searchQuery, selectedRepairStatus != null? List.of(selectedRepairStatus) : null);
                Result<List<RepairRecord>> items = repairService.find(searchQuery, selectedRepairStatus != null? List.of(selectedRepairStatus) : null, pageIndex, PAGE_SIZE);

                if(total.isError()) {
                    root.fireEvent(new NotificationEvent(new Notification("Error", total.message(), AlertMessage.Type.ERROR)));
                    return null;
                }

                if(items.isError()) {
                    root.fireEvent(new NotificationEvent(new Notification("Error", items.message(), AlertMessage.Type.ERROR)));
                    return null;
                }

                return new RepairPagerResult(items.data(), Math.toIntExact(total.data()));
            }
        };
    }

    private void generateTable(){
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

    private void showRepairDetails(RepairRecord repair) {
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

    private void updateRepairDetails() {
        if (selectedRepair == null) {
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

        Result<RepairRecord> result = repairService.update(repairToUpdate);
        if (result.isError()) {
            showRepairUpdateNotification(result.message(), AlertMessage.Type.ERROR);
            return;
        }

        int selectedIndex = repairRecords.indexOf(selectedRepair);
        selectedRepair = result.data();
        if (selectedIndex >= 0) {
            repairRecords.set(selectedIndex, selectedRepair);
        }
        repairDetail.setStatus(getStatusName(selectedRepair));
        showRepairUpdateNotification(result.message(), AlertMessage.Type.SUCCESS);
    }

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

    private record RepairPagerResult(List<RepairRecord> records, int totalRecords) {
    }
}