package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.InputField;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.Pagination;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataColumn;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataTable;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

public class SparePartsController {
    @FXML
    private InputField partIdField;

    @FXML
    private InputField partNameField;

    @FXML
    private InputField categoryField;

    @FXML
    private InputField compatibleDeviceField;

    @FXML
    private InputField unitPriceField;

    @FXML
    private InputField stockQuantityField;

    @FXML
    private InputField reorderLevelField;

    @FXML
    private VBox sparePartsTablePanel;

    private Pagination pagination;

    private Label paginationLabel;

    @FXML
    private void initialize() {
        generateSparePartsTable();
    }

    private void generateSparePartsTable() {
        DataTable<SparePart> table = new DataTable<>();
        table.setMinHeight(360);

        table.addColumns(
                DataColumn.of("Part", SparePart::part).width(205),
                DataColumn.of("Compatible Devices", SparePart::compatibleDevices).width(165),
                DataColumn.of("Unit Price", SparePart::unitPrice).width(105),
                DataColumn.of("Stock", SparePart::stock).width(100),
                DataColumn.of("Status", SparePart::status).width(100),
                DataColumn.actions("Action", this::sparePartActionCell).minWidth(130)
        );

        table.setItems(FXCollections.observableArrayList(
                new SparePart("iPhone 13 OLED Display\nPRT-041 · Display", "Apple iPhone 13 / 13 Pro", "LKR 42,500", "4\nReorder at 3", "In Stock"),
                new SparePart("Samsung EB-BS901 Battery\nPRT-040 · Battery", "Galaxy S22", "LKR 9,800", "2\nReorder at 5", "Low Stock"),
                new SparePart("USB-C Charging Port\nPRT-039 · Charging", "Universal / Android", "LKR 1,850", "18\nReorder at 8", "In Stock"),
                new SparePart("Laptop Cooling Fan 5V\nPRT-038 · Cooling", "HP / Dell / Asus", "LKR 4,200", "3\nReorder at 4", "Low Stock"),
                new SparePart("DDR4 8GB 3200MHz RAM\nPRT-037 · Memory", "Laptop", "LKR 8,900", "11\nReorder at 4", "In Stock"),
                new SparePart("Laptop Keyboard US Layout\nPRT-036 · Input", "Asus VivoBook 14", "LKR 7,250", "6\nReorder at 3", "In Stock")
        ));

        pagination = new Pagination();

        paginationLabel = new Label("Showing 1-%d of %d spare parts".formatted(
                table.getItems().size(), table.getItems().size()));
        paginationLabel.getStyleClass().add("text-caption");
        paginationLabel.setAlignment(Pos.CENTER_LEFT);
        paginationLabel.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(paginationLabel, Priority.ALWAYS);

        HBox paginationContainer = new HBox();
        paginationContainer.setAlignment(Pos.CENTER);
        paginationContainer.getChildren().addAll(paginationLabel, pagination);

        table.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(table, Priority.ALWAYS);
        sparePartsTablePanel.setFillWidth(true);
        sparePartsTablePanel.getChildren().setAll(table, paginationContainer);
    }

    private TableCell<SparePart, SparePart> sparePartActionCell(TableColumn<SparePart, SparePart> column) {
        return new TableCell<>() {
            private final Button editButton = new Button();
            private final Button deleteButton = new Button();
            private final HBox buttons = new HBox(6.0, editButton, deleteButton);

            {
                editButton.setGraphic(new FontIcon(Feather.EDIT));
                deleteButton.setGraphic(new FontIcon(Feather.TRASH));
                editButton.setAccessibleText("Edit spare part");
                deleteButton.setAccessibleText("Delete spare part");
                editButton.setTooltip(new Tooltip("Edit spare part"));
                deleteButton.setTooltip(new Tooltip("Delete spare part"));
                editButton.getStyleClass().addAll("button", "button-outline", "button-sm");
                deleteButton.getStyleClass().addAll("button", "button-destructive", "button-sm");
                buttons.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(SparePart part, boolean empty) {
                super.updateItem(part, empty);

                if (empty || part == null) {
                    setGraphic(null);
                } else {
                    editButton.setOnAction(event -> editPart(part));
                    deleteButton.setOnAction(event -> deletePart(part));
                    setGraphic(buttons);
                }
            }
        };
    }

    @FXML
    private void clearForm() {
        partIdField.clear();
        partNameField.clear();
        categoryField.clear();
        compatibleDeviceField.clear();
        unitPriceField.clear();
        stockQuantityField.clear();
        reorderLevelField.clear();
    }

    @FXML
    private void savePart() {
    }

    @FXML
    private void searchParts() {
    }

    private void editPart(SparePart part) {
    }

    private void deletePart(SparePart part) {
    }

    private record SparePart(String part, String compatibleDevices, String unitPrice, String stock, String status) {
    }
}