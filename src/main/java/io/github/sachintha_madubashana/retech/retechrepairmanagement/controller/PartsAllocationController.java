package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.DialogEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NotificationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.*;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.AppServices;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.SparePartAllocationService;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.SparePartService;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.CurrencyFormater;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertDialog;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertMessage;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.DropdownSelect;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.InputField;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataColumn;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataTable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import lombok.extern.slf4j.Slf4j;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import java.math.BigDecimal;
import java.util.*;

@Slf4j
public class PartsAllocationController {

    private final SparePartAllocationService sparePartAllocationService = AppServices.getInstance().getSparePartAllocationService();
    private final SparePartService sparePartService = AppServices.getInstance().getSparePartService();
    private final ObservableList<SparePartAllocation> allocatedParts = FXCollections.observableArrayList();
    private final Set<SparePartAllocation> modifiedAllocations = Collections.newSetFromMap(new IdentityHashMap<>());

    @FXML
    private VBox root;
    @FXML
    private DropdownSelect<RepairRecord> repairDropdown;
    @FXML
    private DropdownSelect<SpareParts> sparePartDropdown;
    @FXML
    private InputField quantityField;
    @FXML
    private Label repairIssueLabel;
    @FXML
    private Label repairMetaLabel;
    @FXML
    private Label stockValueLabel;
    @FXML
    private Label unitPriceValueLabel;
    @FXML
    private Label allocatedCountLabel;
    @FXML
    private Label totalCostLabel;
    @FXML
    private VBox allocatedTableContainer;
    @FXML
    private Button addPartButton;
    @FXML
    private Button confermActionButton;
    @FXML
    private Button clearButton;

    private DataTable<SparePartAllocation> allocatedPartsTable;
    private RepairRecord selectedRepair;
    private SpareParts selectedPart;

    private boolean restoringRepairSelection;
    private boolean isLoadingSpareParts;
    private boolean isSparePartReloadPending;
    private boolean isLoadingAllocations;
    private boolean isAllocationReloadPending;

    @FXML
    private void initialize() {
        configureDropdowns();
        configureAllocatedPartsTable();
        quantityField.setInputValue("1");

        addPartButton.setOnAction(event -> addPart());
        confermActionButton.setOnAction(event -> confirmAllocation());
        clearButton.setOnAction(event -> clear());
    }

    private void configureDropdowns() {
        repairDropdown.setOnSelectionChanged(event -> {
            if (restoringRepairSelection) {
                return;
            }

            RepairRecord requestedRepair = repairDropdown.getValue();
            boolean repairChanged = !Objects.equals(selectedRepair == null ? null : selectedRepair.getId(),
                    requestedRepair == null ? null : requestedRepair.getId());
            if (!repairChanged) {
                return;
            }

            if (hasUnsavedAllocations() && !confirmDiscardUnsavedAllocations("Switching repairs")) {
                restoringRepairSelection = true;
                try {
                    repairDropdown.setValue(selectedRepair);
                } finally {
                    restoringRepairSelection = false;
                }
                return;
            }

            modifiedAllocations.clear();
            selectedRepair = requestedRepair;
            updateRepairDetails(selectedRepair);
            refreshSparePartDropdown();
            showAllocationsForSelectedRepair();
        });

        sparePartDropdown.setOnSelectionChanged(event -> {
            selectedPart = sparePartDropdown.getValue();
            updateSelectedPartDetails(selectedPart);
        });

        loadRepairRecords();
        loadSpareParts();
    }

    // Loads repairs asynchronously
    private void loadRepairRecords() {
        repairDropdown.setDisable(true);
        Task<Result<List<RepairRecord>>> loadTask = new Task<>() {
            @Override
            protected Result<List<RepairRecord>> call() {
                return AppServices.getInstance().getRepairRecordService().findByStatus(
                        List.of(RepairStatusCode.RECEIVED.toRepairStatus(),
                                RepairStatusCode.DIAGNOSING.toRepairStatus(),
                                RepairStatusCode.IN_PROGRESS.toRepairStatus()), 0, 10);
            }
        };

        loadTask.setOnSucceeded(event -> {
            repairDropdown.setDisable(false);
            Result<List<RepairRecord>> result = loadTask.getValue();
            if (result == null || result.isError() || result.data() == null) {
                showErrorNotification(
                        "Error",
                        result == null ? "Unable to retrieve repair records." : result.message()
                );
                return;
            }

            repairDropdown.getItems().setAll(result.data());
        });

        loadTask.setOnFailed(event -> {
            repairDropdown.setDisable(false);
            Throwable exception = loadTask.getException();
            log.error("Failed to load repairs for spare-part allocation.", exception);
            showErrorNotification(
                    "Error",
                    exception == null ? "Unable to retrieve repair records." : exception.getMessage()
            );
        });

        Thread thread = new Thread(loadTask, "Load Repair Records Thread");
        thread.setDaemon(true);
        thread.start();
    }

    // Loads spare parts asynchronously
    private void loadSpareParts() {
        if (isLoadingSpareParts) {
            isSparePartReloadPending = true;
            return;
        }

        isLoadingSpareParts = true;
        startSparePartLoad();
    }

    private void startSparePartLoad() {
        sparePartDropdown.setDisable(true);
        Task<Result<List<SpareParts>>> loadTask = new Task<>() {
            @Override
            protected Result<List<SpareParts>> call() {
                return sparePartService.find(null, null, 0, 10);
            }
        };

        loadTask.setOnSucceeded(event -> {
            if (startPendingSparePartLoad()) {
                return;
            }

            isLoadingSpareParts = false;
            sparePartDropdown.setDisable(false);
            Result<List<SpareParts>> result = loadTask.getValue();
            if (result == null || result.isError() || result.data() == null) {
                showErrorNotification(
                        "Error",
                        result == null ? "Unable to retrieve spare parts." : result.message()
                );
                return;
            }

            sparePartDropdown.getItems().setAll(result.data());
        });

        loadTask.setOnFailed(event -> {
            Throwable exception = loadTask.getException();
            log.error("Failed to load spare parts for allocation.", exception);
            if (startPendingSparePartLoad()) {
                return;
            }

            isLoadingSpareParts = false;
            sparePartDropdown.setDisable(false);
            showErrorNotification(
                    "Error",
                    exception == null ? "Unable to retrieve spare parts." : exception.getMessage()
            );
        });

        Thread thread = new Thread(loadTask, "Load Spare Parts Thread");
        thread.setDaemon(true);
        thread.start();
    }

    private boolean startPendingSparePartLoad() {
        if (!isSparePartReloadPending) {
            return false;
        }

        isSparePartReloadPending = false;
        startSparePartLoad();
        return true;
    }

    private void refreshSparePartDropdown() {
        sparePartDropdown.getItems().clear();
        sparePartDropdown.clearSelection();
        selectedPart = null;
        updateSelectedPartDetails(null);
        loadSpareParts();
    }

    // Configures the allocated parts table
    private void configureAllocatedPartsTable() {
        allocatedPartsTable = new DataTable<>();
        allocatedPartsTable.setMinHeight(170.0);
        allocatedPartsTable.setPrefHeight(225.0);
        allocatedPartsTable.addColumns(
                DataColumn.<SparePartAllocation, String>of("PART ID", item -> item.getId() == null || item.getId() <= 0 ? "NEW" : item.getSparePart().getFormattedId())
                        .width(125).minWidth(100).sortable(false),
                DataColumn.<SparePartAllocation, String>of("PART NAME", item -> item.getSparePart().getName())
                        .width(250).minWidth(170).sortable(false).cellFactory(this::partNameCell),
                DataColumn.<SparePartAllocation, String>of("UNIT PRICE (LKR)", item -> CurrencyFormater.formatAmount(item.getSparePart().getUnitPrice()))
                        .width(160).minWidth(120).sortable(false),
                DataColumn.of("QUANTITY", SparePartAllocation::getQuantity)
                        .width(110).minWidth(85).alignment(Pos.CENTER).sortable(false),
                DataColumn.<SparePartAllocation, String>of("LINE TOTAL (LKR)", item -> CurrencyFormater.formatAmount(item.getLineTotalPrice()))
                        .width(170).minWidth(130).sortable(false),
                DataColumn.actions("", this::deleteActionCell).width(64).minWidth(58)
        );
        allocatedPartsTable.setEmptyMessage("No parts allocated to this repair yet.");
        allocatedPartsTable.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(allocatedPartsTable, Priority.ALWAYS);
        allocatedPartsTable.setItems(allocatedParts);

        allocatedTableContainer.getChildren().setAll(allocatedPartsTable);
    }

    // Creates a name column
    private TableCell<SparePartAllocation, String> partNameCell(TableColumn<SparePartAllocation, String> column) {
        return new TableCell<>() {
            private final Label nameLabel = new Label();
            private final Label compatibleDevicesLabel = new Label();
            private final Label allocationStatusLabel = new Label("Not saved");
            private final VBox content = new VBox(3, nameLabel, compatibleDevicesLabel, allocationStatusLabel);

            {
                nameLabel.getStyleClass().addAll("text-label-sm", "text-semibold");
                compatibleDevicesLabel.getStyleClass().add("text-caption");
                allocationStatusLabel.getStyleClass().add("allocation-unsaved-label");
            }

            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                SparePartAllocation item = empty ? null : getTableRow().getItem();
                if (item == null) {
                    setGraphic(null);
                } else {
                    nameLabel.setText(item.getSparePart().getName());
                    compatibleDevicesLabel.setText(item.getSparePart().getCompatibleDevices());
                    boolean isUnsaved = item.getId() == null || item.getId() <= 0 || modifiedAllocations.contains(item);
                    allocationStatusLabel.setVisible(isUnsaved);
                    allocationStatusLabel.setManaged(isUnsaved);
                    setGraphic(content);
                }
            }
        };
    }

    private TableCell<SparePartAllocation, SparePartAllocation> deleteActionCell(TableColumn<SparePartAllocation, SparePartAllocation> column) {
        return new TableCell<>() {
            private final Button deleteButton = new Button();

            {
                deleteButton.setGraphic(new FontIcon(Feather.TRASH_2));
                deleteButton.setAccessibleText("Remove allocated part");
                deleteButton.setTooltip(new Tooltip("Remove part"));
                deleteButton.getStyleClass().addAll("button", "button-destructive", "button-icon-sm");
                setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(SparePartAllocation item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    deleteButton.setOnAction(event -> removeAllocatedPart(item));
                    setGraphic(deleteButton);
                }
            }
        };
    }

    private void updateRepairDetails(RepairRecord repair) {
        if (repair == null) {
            repairIssueLabel.setText("Select a repair to view its details.");
            repairMetaLabel.setText("");
            return;
        }
        repairIssueLabel.setText(repair.getReportedFault());
        repairMetaLabel.setText("Technician: %s  ·  Status: %s".formatted(repair.getTechnician().getName(), repair.getRepairStatus().getStatus()));
    }

    private void updateSelectedPartDetails(SpareParts part) {
        if (part == null) {
            stockValueLabel.setText("—");
            unitPriceValueLabel.setText("—");
            return;
        }
        stockValueLabel.setText("%d units".formatted(part.getStockQuantity()));
        unitPriceValueLabel.setText(CurrencyFormater.formatAmount(part.getUnitPrice()));
    }

    private void showAllocationsForSelectedRepair() {
        allocatedParts.clear();
        updateAllocationSummary(allocatedParts);

        if (selectedRepair == null || allocatedPartsTable == null) {
            if (isLoadingAllocations) {
                isAllocationReloadPending = true;
            }
            return;
        }

        if (isLoadingAllocations) {
            isAllocationReloadPending = true;
            return;
        }

        isLoadingAllocations = true;
        setAllocationLoading(true);
        startAllocationLoad(selectedRepair);
    }

    private void startAllocationLoad(RepairRecord repair) {
        Task<Result<List<SparePartAllocation>>> loadTask = new Task<>() {
            @Override
            protected Result<List<SparePartAllocation>> call() {
                return sparePartAllocationService.findByRepairID(repair.getId());
            }
        };

        loadTask.setOnSucceeded(event -> {
            if (startPendingAllocationLoad()) {
                return;
            }

            isLoadingAllocations = false;
            setAllocationLoading(false);
            Result<List<SparePartAllocation>> result = loadTask.getValue();
            if (result == null || result.isError() || result.data() == null) {
                showErrorNotification(
                        "Error",
                        result == null ? "Unable to retrieve allocated parts for the selected repair." : result.message()
                );
                return;
            }

            allocatedParts.setAll(result.data());
            updateAllocationSummary(allocatedParts);
        });

        loadTask.setOnFailed(event -> {
            Throwable exception = loadTask.getException();
            log.error("Failed to load allocated parts for the selected repair.", exception);
            if (startPendingAllocationLoad()) {
                return;
            }

            isLoadingAllocations = false;
            setAllocationLoading(false);
            showErrorNotification("Error", exception == null ? "Unable to retrieve allocated parts for the selected repair." : exception.getMessage());
        });

        Thread thread = new Thread(loadTask, "Load Repair Allocations Thread");
        thread.setDaemon(true);
        thread.start();
    }

    private boolean startPendingAllocationLoad() {
        if (!isAllocationReloadPending) {
            return false;
        }

        isAllocationReloadPending = false;
        if (selectedRepair == null || allocatedPartsTable == null) {
            isLoadingAllocations = false;
            setAllocationLoading(false);
            return true;
        }

        startAllocationLoad(selectedRepair);
        return true;
    }

    private void setAllocationLoading(boolean isLoading) {
        addPartButton.setDisable(isLoading);
        confermActionButton.setDisable(isLoading);
        clearButton.setDisable(isLoading);
    }

    private void addPart() {
        if (selectedRepair == null) {
            quantityField.setErrorMessage("Select a repair first.");
            return;
        }

        SpareParts part = sparePartDropdown.getValue();
        if (part == null) {
            quantityField.setErrorMessage("Select a spare part first.");
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityField.getInputValue());
        } catch (NumberFormatException _) {
            quantityField.setErrorMessage("Enter a valid quantity.");
            return;
        }
        if (quantity < 1) {
            quantityField.setErrorMessage("Quantity must be at least 1.");
            return;
        }

        if (part.getStockQuantity() < quantity) {
            quantityField.setErrorMessage("Requested quantity exceeds available stock.");
            return;
        }

        SparePartAllocation foundAllocation = allocatedParts.stream().filter(a -> Objects.equals(a.getSparePart().getId(), part.getId())).findFirst().orElse(null);

        if (foundAllocation != null) {
            foundAllocation.setQuantity(foundAllocation.getQuantity() + quantity);
            foundAllocation.setLineTotalPrice(foundAllocation.getRecordedUnitPrice().multiply(BigDecimal.valueOf(foundAllocation.getQuantity())));
            modifiedAllocations.add(foundAllocation);
            allocatedParts.set(allocatedParts.indexOf(foundAllocation), foundAllocation);
        } else {
            SparePartAllocation allocation = new SparePartAllocation(null, selectedRepair, part, quantity,
                    part.getUnitPrice(), part.getUnitPrice().multiply(BigDecimal.valueOf(quantity)), null);
            allocatedParts.add(allocation);
        }

        part.setStockQuantity(part.getStockQuantity() - quantity);
        quantityField.clearError();
        quantityField.setInputValue("1");
        updateAllocationSummary(allocatedParts);
        updateSelectedPartDetails(part);
    }

    private void confirmAllocation() {
        if (selectedRepair == null) {
            showErrorNotification("Select a repair", "Select a repair before confirming its parts allocation.");
            return;
        }
        if (allocatedParts.isEmpty()) {
            showErrorNotification("No parts to allocate", "Add at least one spare part before confirming.");
            return;
        }

        for (SparePartAllocation allocation : allocatedParts) {
            allocation.setRepairRecord(selectedRepair);
            Result<SparePartAllocation> result = allocation.getId() == null || allocation.getId() <= 0
                    ? sparePartAllocationService.add(allocation)
                    : sparePartAllocationService.update(allocation);
            if (result.isError()) {
                allocatedPartsTable.refresh();
                showErrorNotification(result.message(), result.description());
                return;
            }
            modifiedAllocations.remove(allocation);
            allocatedPartsTable.refresh();
        }

        modifiedAllocations.clear();
        showSuccessNotification("Allocation saved", "Spare parts have been allocated to the selected repair.");
        showAllocationsForSelectedRepair();
    }

    private boolean hasUnsavedAllocations() {
        return allocatedParts.stream().anyMatch(allocation -> allocation.getId() == null
                || allocation.getId() <= 0 || modifiedAllocations.contains(allocation));
    }

    private boolean confirmDiscardUnsavedAllocations(String action) {
        boolean[] discardChanges = {false};
        DialogData dialogData = new DialogData();
        dialogData.setIcon(new FontIcon(Feather.ALERT_CIRCLE));
        dialogData.setType(AlertDialog.Type.DESTRUCTIVE);
        dialogData.setTitle("Unsaved Allocation Changes");
        dialogData.setDescription("This repair has parts that have not been saved. %s will discard these changes."
                .formatted(action));
        dialogData.setConfirmButtonText("Discard Changes");
        dialogData.setCancelButtonText("Keep Editing");
        dialogData.setOnConfirm(() -> discardChanges[0] = true);

        root.fireEvent(new DialogEvent(dialogData));
        return discardChanges[0];
    }

    private void removeAllocatedPart(SparePartAllocation item) {
        DialogData dialogData = new DialogData();
        dialogData.setIcon(new FontIcon(Feather.TRASH_2));
        dialogData.setType(AlertDialog.Type.DESTRUCTIVE);
        dialogData.setTitle("Confirmation");
        dialogData.setDescription("Are you sure you want to remove this allocated part?");
        dialogData.setConfirmButtonText("Remove");
        dialogData.setCancelButtonText("Cancel");
        dialogData.setOnConfirm(() -> {
            if (item.getId() != null && item.getId() > 0) {
                Result<Void> result = sparePartAllocationService.delete(item.getId());
                if (result.isError()) {
                    showErrorNotification(result.message(), result.description());
                    return;
                }
            }
            modifiedAllocations.remove(item);
            allocatedParts.remove(item);
            updateAllocationSummary(allocatedParts);
            if (selectedPart != null && Objects.equals(selectedPart.getId(), item.getSparePart().getId())) {
                selectedPart.setStockQuantity(selectedPart.getStockQuantity() + item.getQuantity());
                updateSelectedPartDetails(selectedPart);
            }
        });

        root.fireEvent(new DialogEvent(dialogData));
    }

    private void updateAllocationSummary(ObservableList<SparePartAllocation> allocatedParts) {
        BigDecimal total = allocatedParts.stream()
                .map(SparePartAllocation::getLineTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        allocatedCountLabel.setText("%d line item%s".formatted(allocatedParts.size(), allocatedParts.size() == 1 ? "" : "s"));
        totalCostLabel.setText(CurrencyFormater.formatAmount(total));
    }

    private void showErrorNotification(String title, String message) {
        root.fireEvent(new NotificationEvent(new Notification(title, message, AlertMessage.Type.ERROR)));
    }

    private void showSuccessNotification(String title, String message) {
        root.fireEvent(new NotificationEvent(new Notification(title, message, AlertMessage.Type.SUCCESS)));
    }

    // Clears the form and resets the state
    private void clear() {
        if (hasUnsavedAllocations() && !confirmDiscardUnsavedAllocations("Clearing the form")) {
            return;
        }

        allocatedParts.clear();
        modifiedAllocations.clear();
        quantityField.clearError();
        repairDropdown.clearSelection();
        sparePartDropdown.clearSelection();
        quantityField.setInputValue("1");
        updateRepairDetails(null);
        updateSelectedPartDetails(null);
        updateAllocationSummary(allocatedParts);
    }
}