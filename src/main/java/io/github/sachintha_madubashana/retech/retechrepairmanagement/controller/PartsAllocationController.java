package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.DropdownSelect;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.InputField;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataColumn;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataTable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PartsAllocationController {

    private static final NumberFormat CURRENCY_FORMAT = createCurrencyFormat();
    private final List<RepairOption> repairs = List.of(
            new RepairOption("REP-1024 — Kasun Perera — iPhone 13 Pro", "REP-1024", "Cracked display, touch unresponsive", "D. Fernando", "In Progress"),
            new RepairOption("REP-1023 — Nethmi Silva — Dell Inspiron 15", "REP-1023", "Laptop does not power on", "A. Jayasinghe", "Diagnosing"),
            new RepairOption("REP-1022 — M. Rizwan — Samsung Galaxy S22", "REP-1022", "Battery drains quickly", "D. Fernando", "Ready for Collection")
    );
    private final List<SparePart> spareParts = List.of(
            new SparePart("PRT-041", "iPhone 13 OLED Display", "Apple iPhone 13 / 13 Pro", new BigDecimal("42500"), 4),
            new SparePart("PRT-039", "USB-C Charging Port", "Universal / Android", new BigDecimal("1850"), 18),
            new SparePart("PRT-040", "Samsung EB-BS901 Battery", "Samsung Galaxy S22", new BigDecimal("9800"), 2),
            new SparePart("PRT-038", "Laptop Cooling Fan 5V", "HP / Dell / Asus", new BigDecimal("4200"), 3),
            new SparePart("PRT-037", "DDR4 8GB 3200MHz RAM", "Laptop", new BigDecimal("8900"), 11)
    );
    private final Map<String, ObservableList<AllocatedPart>> allocations = new LinkedHashMap<>();

    @FXML
    private DropdownSelect<RepairOption> repairDropdown;
    @FXML
    private DropdownSelect<SparePart> sparePartDropdown;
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

    private DataTable<AllocatedPart> allocatedPartsTable;
    private RepairOption selectedRepair;

    @FXML
    private void initialize() {
        configureDropdowns();
        configureAllocatedPartsTable();
        quantityField.setInputValue("1");
        updateSelectedPartDetails(sparePartDropdown.getValue());
        showAllocationsForSelectedRepair();
    }

    private void configureDropdowns() {
        repairDropdown.getItems().setAll(repairs);
        repairDropdown.setValue(repairs.getFirst());
        repairDropdown.setOnSelectionChanged(event -> {
            selectedRepair = repairDropdown.getValue();
            updateRepairDetails(selectedRepair);
            showAllocationsForSelectedRepair();
        });
        selectedRepair = repairDropdown.getValue();
        updateRepairDetails(selectedRepair);

        sparePartDropdown.getItems().setAll(spareParts);
        sparePartDropdown.setValue(spareParts.getFirst());
        sparePartDropdown.setOnSelectionChanged(event -> updateSelectedPartDetails(sparePartDropdown.getValue()));
    }

    private void configureAllocatedPartsTable() {
        allocatedPartsTable = new DataTable<>();
        allocatedPartsTable.setMinHeight(170.0);
        allocatedPartsTable.setPrefHeight(225.0);
        allocatedPartsTable.addColumns(
                DataColumn.<AllocatedPart, String>of("PART ID", item -> item.part().id())
                        .width(125).minWidth(100).sortable(false),
                DataColumn.<AllocatedPart, String>of("PART NAME", item -> item.part().name())
                        .width(250).minWidth(170).sortable(false).cellFactory(this::partNameCell),
                DataColumn.<AllocatedPart, String>of("UNIT PRICE (LKR)", item -> formatNumber(item.part().unitPrice()))
                        .width(160).minWidth(120).sortable(false),
                DataColumn.<AllocatedPart, Integer>of("QUANTITY", AllocatedPart::quantity)
                        .width(110).minWidth(85).alignment(Pos.CENTER).sortable(false),
                DataColumn.<AllocatedPart, String>of("LINE TOTAL (LKR)", item -> formatNumber(item.lineTotal()))
                        .width(170).minWidth(130).sortable(false),
                DataColumn.actions("", this::deleteActionCell).width(64).minWidth(58)
        );
        allocatedPartsTable.setEmptyMessage("No parts allocated to this repair yet.");
        allocatedPartsTable.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(allocatedPartsTable, Priority.ALWAYS);
        allocatedTableContainer.getChildren().setAll(allocatedPartsTable);
    }

    private TableCell<AllocatedPart, String> partNameCell(TableColumn<AllocatedPart, String> column) {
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
                AllocatedPart item = empty ? null : getTableRow().getItem();
                if (item == null) {
                    setGraphic(null);
                } else {
                    nameLabel.setText(item.part().name());
                    compatibleDevicesLabel.setText(item.part().compatibleDevices());
                    setGraphic(content);
                }
            }
        };
    }

    private TableCell<AllocatedPart, AllocatedPart> deleteActionCell(TableColumn<AllocatedPart, AllocatedPart> column) {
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
            protected void updateItem(AllocatedPart item, boolean empty) {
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

    private void updateRepairDetails(RepairOption repair) {
        if (repair == null) {
            repairIssueLabel.setText("Select a repair to view its details.");
            repairMetaLabel.setText("");
            return;
        }
        repairIssueLabel.setText(repair.issue());
        repairMetaLabel.setText("Technician: %s  ·  Status: %s".formatted(repair.technician(), repair.status()));
    }

    private void updateSelectedPartDetails(SparePart part) {
        if (part == null) {
            stockValueLabel.setText("—");
            unitPriceValueLabel.setText("—");
            return;
        }
        stockValueLabel.setText("%d units".formatted(part.stockQuantity()));
        unitPriceValueLabel.setText("LKR " + formatNumber(part.unitPrice()));
    }

    private void showAllocationsForSelectedRepair() {
        if (selectedRepair == null || allocatedPartsTable == null) {
            return;
        }
        if (!allocations.containsKey(selectedRepair.repairId())) {
            ObservableList<AllocatedPart> initialAllocation = FXCollections.observableArrayList();
            if ("REP-1024".equals(selectedRepair.repairId())) {
                initialAllocation.addAll(
                        new AllocatedPart(spareParts.get(1), 1),
                        new AllocatedPart(spareParts.getFirst(), 1)
                );
            }
            allocations.put(selectedRepair.repairId(), initialAllocation);
        }
        ObservableList<AllocatedPart> repairAllocations = allocations.get(selectedRepair.repairId());
        allocatedPartsTable.setItems(repairAllocations);
        updateAllocationSummary(repairAllocations);
    }

    @FXML
    private void addPart() {
        SparePart part = sparePartDropdown.getValue();
        if (part == null) {
            quantityField.setErrorMessage("Select a spare part first.");
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityField.getInputValue());
        } catch (NumberFormatException exception) {
            quantityField.setErrorMessage("Enter a valid quantity.");
            return;
        }
        if (quantity < 1) {
            quantityField.setErrorMessage("Quantity must be at least 1.");
            return;
        }

        ObservableList<AllocatedPart> repairAllocations = allocations.computeIfAbsent(
                selectedRepair.repairId(), ignored -> FXCollections.observableArrayList());
        int alreadyAllocated = repairAllocations.stream()
                .filter(item -> item.part().id().equals(part.id()))
                .mapToInt(AllocatedPart::quantity)
                .sum();
        int availableQuantity = part.stockQuantity() - alreadyAllocated;
        if (quantity > availableQuantity) {
            quantityField.setErrorMessage("Only %d unit(s) are available.".formatted(Math.max(availableQuantity, 0)));
            return;
        }

        AllocatedPart existing = repairAllocations.stream()
                .filter(item -> item.part().id().equals(part.id()))
                .findFirst()
                .orElse(null);
        if (existing == null) {
            repairAllocations.add(new AllocatedPart(part, quantity));
        } else {
            repairAllocations.set(repairAllocations.indexOf(existing),
                    new AllocatedPart(part, existing.quantity() + quantity));
        }
        quantityField.clearError();
        quantityField.setInputValue("1");
        updateAllocationSummary(repairAllocations);
    }

    private void removeAllocatedPart(AllocatedPart item) {
        ObservableList<AllocatedPart> repairAllocations = allocations.get(selectedRepair.repairId());
        if (repairAllocations != null) {
            repairAllocations.remove(item);
            updateAllocationSummary(repairAllocations);
        }
    }

    private void updateAllocationSummary(ObservableList<AllocatedPart> repairAllocations) {
        BigDecimal total = repairAllocations.stream()
                .map(AllocatedPart::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        allocatedCountLabel.setText("%d line item%s".formatted(
                repairAllocations.size(), repairAllocations.size() == 1 ? "" : "s"));
        totalCostLabel.setText("LKR " + CURRENCY_FORMAT.format(total));
    }

    @FXML
    private void confirmAllocation() {

    }

    private String formatNumber(BigDecimal amount) {
        return NumberFormat.getNumberInstance(Locale.US).format(amount);
    }

    private static NumberFormat createCurrencyFormat() {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.US);
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);
        return format;
    }

    private record RepairOption(String displayName, String repairId, String issue, String technician, String status) {
        @Override
        public String toString() {
            return displayName;
        }
    }

    private record SparePart(String id, String name, String compatibleDevices, BigDecimal unitPrice, int stockQuantity) {
        @Override
        public String toString() {
            return "%s (%s)".formatted(name, id);
        }
    }

    private record AllocatedPart(SparePart part, int quantity) {
        private BigDecimal lineTotal() {
            return part.unitPrice().multiply(BigDecimal.valueOf(quantity));
        }
    }
}