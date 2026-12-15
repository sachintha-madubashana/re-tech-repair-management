package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.DialogEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NotificationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.*;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.AppServices;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.CurrencyFormater;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertDialog;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertMessage;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.DropdownSelect;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.InputField;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataColumn;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataTable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class PartsAllocationController {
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

    private ObservableList<SparePartAllocation> allocatedParts;

    @FXML
    private void initialize() {
        allocatedParts = FXCollections.observableArrayList();

        configureDropdowns();
        configureAllocatedPartsTable();
        quantityField.setInputValue("1");

        addPartButton.setOnAction(event -> addPart());
        confermActionButton.setOnAction(event -> confirmAllocation());
        clearButton.setOnAction(event -> clear());
    }

    private void configureDropdowns() {
        repairDropdown.getItems().setAll(getRepairRecords());
        repairDropdown.setOnSelectionChanged(event -> {
            selectedRepair = repairDropdown.getValue();
            updateRepairDetails(selectedRepair);
            refreshSparePartDropdown();
            showAllocationsForSelectedRepair();
        });

        sparePartDropdown.getItems().setAll(getSpareParts());
        sparePartDropdown.setOnSelectionChanged(event -> {
            selectedPart = sparePartDropdown.getValue();
            updateSelectedPartDetails(selectedPart);
        });
    }

    private List<RepairRecord> getRepairRecords() {
        Result<List<RepairRecord>> result = AppServices.getInstance().getRepairRecordService().findByStatus(
                List.of(new RepairStatus("Received"),
                        new RepairStatus("Diagnosing"),
                        new RepairStatus("In Progress")), 0, 10);
        if (result.isSuccess()) {
            return result.data();
        } else {
            root.fireEvent(new NotificationEvent(new Notification("Error", "Unable to retrieve repair records.", AlertMessage.Type.ERROR)));
            return Collections.emptyList();
        }
    }

    private List<SpareParts> getSpareParts() {
        Result<List<SpareParts>> result = AppServices.getInstance().getSparePartService().find(null, null, 0, 10);
        if (result.isSuccess()) {
            return result.data();
        } else {
            root.fireEvent(new NotificationEvent(new Notification("Error", "Unable to retrieve spare parts.", AlertMessage.Type.ERROR)));
            return Collections.emptyList();
        }
    }

    private void refreshSparePartDropdown() {
        sparePartDropdown.getItems().setAll(getSpareParts());
        sparePartDropdown.clearSelection();
        selectedPart = null;
        updateSelectedPartDetails(null);
    }

    private void configureAllocatedPartsTable() {
        allocatedPartsTable = new DataTable<>();
        allocatedPartsTable.setMinHeight(170.0);
        allocatedPartsTable.setPrefHeight(225.0);
        allocatedPartsTable.addColumns(
                DataColumn.<SparePartAllocation, String>of("PART ID", item -> item.getId() == null || item.getId() <= 0 ? "NEW" : "PRT" + item.getId())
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

    private TableCell<SparePartAllocation, String> partNameCell(TableColumn<SparePartAllocation, String> column) {
        return new TableCell<>() {
            private final Label nameLabel = new Label();
            private final Label compatibleDevicesLabel = new Label();
            private final VBox content = new VBox(3, nameLabel, compatibleDevicesLabel);

            {
                nameLabel.getStyleClass().addAll("text-label-sm", "text-semibold");
                compatibleDevicesLabel.getStyleClass().add("text-caption");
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
        if (selectedRepair == null || allocatedPartsTable == null) {
            return;
        }

        Result<List<SparePartAllocation>> result = AppServices.getInstance().getSparePartAllocationService().findByRepairID(selectedRepair.getId());
        if (result.isError()) {
            root.fireEvent(new NotificationEvent(new Notification("Error", "Unable to retrieve allocated parts for the selected repair.", AlertMessage.Type.ERROR)));
            allocatedParts.clear();
            return;
        }

        allocatedParts.setAll(result.data());
        updateAllocationSummary(allocatedParts);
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

        if(part.getStockQuantity() < quantity) {
            quantityField.setErrorMessage("Requested quantity exceeds available stock.");
            return;
        }

        SparePartAllocation foundAllocation = allocatedParts.stream().filter(a -> Objects.equals(a.getSparePart().getId(), part.getId())).findFirst().orElse(null);

        if (foundAllocation != null) {
            foundAllocation.setQuantity(foundAllocation.getQuantity() + quantity);
            foundAllocation.setLineTotalPrice(foundAllocation.getRecordedUnitPrice().multiply(BigDecimal.valueOf(foundAllocation.getQuantity())));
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
            root.fireEvent(new NotificationEvent(new Notification("Select a repair", "Select a repair before confirming its parts allocation.", AlertMessage.Type.ERROR)));
            return;
        }
        if (allocatedParts.isEmpty()) {
            root.fireEvent(new NotificationEvent(new Notification("No parts to allocate", "Add at least one spare part before confirming.", AlertMessage.Type.ERROR)));
            return;
        }

        for (SparePartAllocation allocation : allocatedParts) {
            allocation.setRepairRecord(selectedRepair);
            Result<SparePartAllocation> result = allocation.getId() == null || allocation.getId() <= 0
                    ? AppServices.getInstance().getSparePartAllocationService().add(allocation)
                    : AppServices.getInstance().getSparePartAllocationService().update(allocation);
            if (result.isError()) {
                root.fireEvent(new NotificationEvent(new Notification(result.message(), result.description(), AlertMessage.Type.ERROR)));
                return;
            }
        }

        root.fireEvent(new NotificationEvent(new Notification("Allocation saved", "Spare parts have been allocated to the selected repair.", AlertMessage.Type.SUCCESS)));
        showAllocationsForSelectedRepair();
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
                Result<Void> result = AppServices.getInstance().getSparePartAllocationService().delete(item.getId());
                if (result.isError()) {
                    root.fireEvent(new NotificationEvent(new Notification(result.message(), result.description(), AlertMessage.Type.ERROR)));
                    return;
                }
            }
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

    private void clear() {
        quantityField.clearError();
        repairDropdown.clearSelection();
        sparePartDropdown.clearSelection();
        quantityField.setInputValue("1");
        allocatedParts.clear();
        updateRepairDetails(null);
        updateSelectedPartDetails(null);
        updateAllocationSummary(allocatedParts);
    }
}