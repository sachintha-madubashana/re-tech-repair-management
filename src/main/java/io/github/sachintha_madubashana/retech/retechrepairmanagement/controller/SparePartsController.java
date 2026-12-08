package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NotificationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Notification;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.SparePartCategory;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.SpareParts;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.AppServices;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertMessage;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.DropdownSelect;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.InputField;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.Pagination;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataColumn;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataTable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.List;

public class SparePartsController {

    @FXML
    private HBox root;

    @FXML
    private InputField partIdField;

    @FXML
    private InputField partNameField;

    @FXML
    private DropdownSelect<SparePartCategory> categorySelect;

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

    @FXML
    private InputField searchField;

    @FXML
    private Button saveButton;

    @FXML
    private Button clearButton;

    @FXML
    private Button searchButton;

    private Pagination pagination;

    private Label paginationLabel;

    private ObservableList<SpareParts> spareParts;

    @FXML
    private void initialize() {
        spareParts = FXCollections.observableArrayList();
        categorySelect.setItems(FXCollections.observableArrayList(AppServices.getInstance().getSparePartCategoryService().findAll().data()));

        Result<List<SpareParts>> sparePartsResult = AppServices.getInstance().getSparePartService().find("", null, 0, 10);
        if (sparePartsResult.isError()) {
            root.fireEvent(new NotificationEvent(new Notification("Error", "Failed to load spare parts: " + sparePartsResult.message(), AlertMessage.Type.ERROR)));
            return;
        }
        spareParts.addAll(sparePartsResult.isSuccess() ? sparePartsResult.data() : List.of());

        generateSparePartsTable();
        clearButton.setOnAction(event -> clearForm());
    }

    private void generateSparePartsTable() {
        DataTable<SpareParts> table = new DataTable<>();
        table.setMinHeight(360);

        table.addColumns(
                DataColumn.of("Part", SpareParts::getName).width(300).sortable(false).cellFactory(this::partCell),
                DataColumn.of("Compatible Devices", SpareParts::getCompatibleDevices).width(200),
                DataColumn.of("Unit Price", SpareParts::getUnitPrice).width(80),
                DataColumn.of("Stock", SpareParts::getStockQuantity).width(80),
                DataColumn.of("Status", this::partStatus).width(100),
                DataColumn.actions("Action", this::sparePartActionCell).minWidth(130)
        );

        table.setItems(spareParts);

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

    private TableCell<SpareParts, String> partCell(TableColumn<SpareParts, String> column) {
        return new TableCell<>() {
            private final VBox content = new VBox(4);
            private final Label partName = new Label();
            private final Label partIdAndCategory = new Label();

            {
                partName.getStyleClass().addAll("text-label-sm", "text-semibold");
                partIdAndCategory.getStyleClass().add("text-caption");
                content.getChildren().addAll(partName, partIdAndCategory);
            }

            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                SpareParts sparePart = empty ? null : getTableRow().getItem();
                if (sparePart == null) {
                    setGraphic(null);
                } else {
                    partName.setText(sparePart.getName());
                    partIdAndCategory.setText(formatPartIdAndCategory(sparePart));
                    setGraphic(content);
                }
            }
        };
    }

    private TableCell<SpareParts, SpareParts> sparePartActionCell(TableColumn<SpareParts, SpareParts> column) {
        return new TableCell<>() {
            private final Button editButton = new Button();
            private final Button deleteButton = new Button();

            private final HBox container = new HBox(6, editButton, deleteButton);

            {
                editButton.setGraphic(new FontIcon(Feather.EDIT));
                deleteButton.setGraphic(new FontIcon(Feather.TRASH));

                editButton.getStyleClass().addAll("button", "button-outline", "button-sm");
                deleteButton.getStyleClass().addAll("button", "button-destructive", "button-sm");

                editButton.setAccessibleText("Edit spare part");
                deleteButton.setAccessibleText("Delete spare part");

                Tooltip editTooltip = new Tooltip("Edit spare part");
                editTooltip.setShowDelay(Duration.millis(500));
                editButton.setTooltip(editTooltip);

                Tooltip deleteTooltip = new Tooltip("Delete spare part");
                deleteTooltip.setShowDelay(Duration.millis(500));
                deleteButton.setTooltip(deleteTooltip);

                container.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(SpareParts item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    editButton.setOnAction(event -> editPart(item));
                    deleteButton.setOnAction(event -> deletePart(item));

                    setGraphic(container);
                }
            }
        };
    }

    private void clearForm() {
        partIdField.clear();
        partNameField.clear();
        categorySelect.clearSelection();
        compatibleDeviceField.clear();
        unitPriceField.clear();
        stockQuantityField.clear();
        reorderLevelField.clear();
        searchField.clear();
    }

    private void editPart(SpareParts part) {
    }

    private void deletePart(SpareParts part) {
    }

    private String partStatus(SpareParts part) {
        if (part == null) {
            return "—";
        }
        if (part.getStockQuantity() == 0) {
            return "Out of Stock";
        }
        return part.getStockQuantity() <= part.getReorderLevel() ? "Low Stock" : "In Stock";
    }

    private String formatPartIdAndCategory(SpareParts part) {
        if (part == null || part.getId() == null || part.getCategory() == null) {
            return "—";
        }
        return "PRT" + part.getId() + " • " + part.getCategory().getName();
    }
}