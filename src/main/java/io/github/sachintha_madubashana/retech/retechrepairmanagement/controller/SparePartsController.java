package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.DialogEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NotificationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.DialogData;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Notification;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.SparePartCategory;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.SpareParts;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.AppServices;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.SparePartService;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.*;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.Pagination;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataColumn;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataTable;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Slf4j
public class SparePartsController {
    private static final int PAGE_SIZE = 10;

    private final SparePartService sparePartService = AppServices.getInstance().getSparePartService();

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

    private final ObservableList<SpareParts> spareParts = FXCollections.observableArrayList();
    private final ObservableList<SparePartCategory> categories = FXCollections.observableArrayList();

    private String searchTerms = "";
    private int loadRequestId;
    private SpareParts editingPart;

    @FXML
    private void initialize() {
        categorySelect.setItems(categories);

        loadCategories();
        generateSparePartsTable();

        initializeListeners();
        loadSpareParts();
    }

    private void initializeListeners() {
        searchField.setOnInputChange((obs, oldValue, newValue) -> {
            filterSpareParts(newValue);
        });

        saveButton.setOnAction(event -> save());
        clearButton.setOnAction(event -> clearForm());
        searchButton.setOnAction(event -> filterSpareParts(searchField.getInputValue()));
    }

    private void loadCategories() {
        Task<List<SparePartCategory>> loadTask = new Task<>() {
            @Override
            protected List<SparePartCategory> call() {
                Result<List<SparePartCategory>> categoryResult = AppServices.getInstance()
                        .getSparePartCategoryService().findAll();
                if (categoryResult.isError() || categoryResult.data() == null) {
                    throw new IllegalStateException(Objects.toString(
                            categoryResult.message(), "Failed to load spare part categories."));
                }
                return categoryResult.data();
            }
        };

        loadTask.setOnSucceeded(event -> categories.setAll(loadTask.getValue()));
        loadTask.setOnFailed(event -> {
            Throwable exception = loadTask.getException();
            log.error("Failed to load spare part categories.", exception);
            root.fireEvent(new NotificationEvent(new Notification(
                    "Error", exception == null ? "Failed to load spare part categories." : exception.getMessage(), AlertMessage.Type.ERROR
            )));
        });

        Thread thread = new Thread(loadTask, "Load Spare Part Categories Thread");
        thread.setDaemon(true);
        thread.start();
    }

    private void generateSparePartsTable() {
        DataTable<SpareParts> table = new DataTable<>();
        table.setMinHeight(360);

        table.addColumns(
                DataColumn.of("Part", SpareParts::getName).width(280).sortable(false).cellFactory(this::partCell),
                DataColumn.of("Compatible Devices", SpareParts::getCompatibleDevices).width(180),
                DataColumn.of("Unit Price", SpareParts::getUnitPrice).width(80).alignment(Pos.CENTER_RIGHT),
                DataColumn.of("Stock", SpareParts::getStockQuantity).width(60).alignment(Pos.CENTER),
                DataColumn.of("Status", this::partStatus).width(80),
                DataColumn.actions("Action", this::sparePartActionCell).minWidth(80)
        );

        table.setItems(spareParts);

        pagination = new Pagination();
        pagination.currentPageProperty().addListener((observable, oldPage, newPage) -> loadSpareParts());

        paginationLabel = new Label("Showing 0-0 of 0 spare parts");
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
        clearFormErrors();
        editingPart = null;
        saveButton.setText("Save Part");
    }

    private void filterSpareParts(String searchText) {
        searchTerms = searchText == null ? "" : searchText;
        if (pagination.getCurrentPage() == 1) {
            loadSpareParts();
        } else {
            pagination.setCurrentPage(1);
        }
    }

    private void loadSpareParts() {
        int requestId = ++loadRequestId;
        int pageIndex = pagination.getCurrentPage() - 1;
        String query = searchTerms;

        Task<SparePartPageResult> loadTask = new Task<>() {
            @Override
            protected SparePartPageResult call() {
                Result<Long> countResult = sparePartService.count(query, null);
                if (countResult.isError()) {
                    root.fireEvent(new NotificationEvent(new Notification("Error", "Failed to load spare part count: " + countResult.message(), AlertMessage.Type.ERROR)));
                    return null;
                }

                Result<List<SpareParts>> sparePartsResult = sparePartService.find(query, null, pageIndex, PAGE_SIZE);
                if (sparePartsResult.isError()) {
                    root.fireEvent(new NotificationEvent(new Notification("Error", "Failed to load spare parts: " + sparePartsResult.message(), AlertMessage.Type.ERROR)));
                    return null;
                }
                return new SparePartPageResult(countResult.data(), sparePartsResult.data());
            }
        };

        loadTask.setOnSucceeded(e -> {
            if (requestId != loadRequestId) {
                return;
            }

            SparePartPageResult result = loadTask.getValue();

            if (result == null) {
                root.fireEvent(new NotificationEvent(new Notification("Error", "Failed to load spare parts", AlertMessage.Type.ERROR)));
                return;
            }

            spareParts.setAll(result.spareParts());

            int firstRecordIndex = pageIndex * PAGE_SIZE + 1;
            int lastRecordIndex = firstRecordIndex + result.spareParts.size() - 1;
            pagination.setPageCount((int) Math.ceil((double) result.totalSpareParts / PAGE_SIZE));

            paginationLabel.setText("Showing %d-%d of %d spare parts".formatted(
                    firstRecordIndex, lastRecordIndex, result.totalSpareParts()));
        });

        loadTask.setOnFailed(e -> {
            Throwable exception = loadTask.getException();
            log.error("Failed to load spare parts.", exception);
            if (requestId != loadRequestId) {
                return;
            }
            paginationLabel.setText("Failed to load spare parts.");
            root.fireEvent(new NotificationEvent(new Notification("Error", exception.getMessage(), AlertMessage.Type.ERROR)));
        });

        Thread thread = new Thread(loadTask, "load-spare-parts-" + requestId);
        thread.setDaemon(true);
        thread.start();
    }

    private void save() {
        SpareParts sparePart = createSparePartFromForm(editingPart == null ? null : editingPart.getId());
        if (sparePart == null) {
            return;
        }

        boolean updating = editingPart != null;
        root.fireEvent(new DialogEvent(new DialogData(
                AlertDialog.Type.PRIMARY,
                updating ? "Update Spare Part?" : "Save Spare Part?",
                updating ? "This action will update the spare part information." : "This action will add the spare part to inventory.",
                new FontIcon(updating ? Feather.EDIT : Feather.PLUS),
                updating ? "Update" : "Save",
                "Cancel",
                () -> {
                    Result<SpareParts> result = updating
                            ? sparePartService.update(sparePart)
                            : sparePartService.register(sparePart);
                    if (handleSaveResult(result)) {
                        clearForm();
                        refreshSpareParts();
                    }
                },
                () -> root.fireEvent(new NotificationEvent(new Notification(
                        updating ? "Update canceled" : "Save canceled",
                        "The spare part was not changed.", AlertMessage.Type.INFO)))
        )));
    }

    private void editPart(SpareParts part) {
        editingPart = part;
        partIdField.setInputValue(part.getId() == null ? "" : part.getFormattedId());
        partNameField.setInputValue(part.getName());
        categorySelect.setValue(part.getCategory());
        compatibleDeviceField.setInputValue(part.getCompatibleDevices());
        unitPriceField.setInputValue(part.getUnitPrice() == null ? "" : part.getUnitPrice().toPlainString());
        stockQuantityField.setInputValue(part.getStockQuantity() == null ? "" : part.getStockQuantity().toString());
        reorderLevelField.setInputValue(part.getReorderLevel() == null ? "" : part.getReorderLevel().toString());
        clearFormErrors();
        saveButton.setText("Update Part");
    }

    private void deletePart(SpareParts part) {
        root.fireEvent(new DialogEvent(new DialogData(
                AlertDialog.Type.PRIMARY,
                "Delete Spare Part?",
                "Are you sure you want to delete %s? This action cannot be undone.".formatted(part.getName()),
                new FontIcon(Feather.TRASH),
                "Delete",
                "Cancel",
                () -> {
                    Result<Void> result = sparePartService.deleteById(part.getId());
                    showResult(result);
                    if (result.isSuccess()) {
                        if (editingPart != null && editingPart.getId().equals(part.getId())) {
                            clearForm();
                        }
                        refreshSpareParts();
                    }
                },
                () -> root.fireEvent(new NotificationEvent(new Notification("Delete canceled", "The spare part was not deleted.", AlertMessage.Type.INFO)))
        )));
    }

    private SpareParts createSparePartFromForm(Integer id) {
        clearFormErrors();

        String name = partNameField.getInputValue().trim();
        String compatibleDevices = compatibleDeviceField.getInputValue().trim();
        SparePartCategory category = categorySelect.getValue();
        String nameError = name.isEmpty() || name.length() > 100
                ? "A spare part name of 1 to 100 characters is required."
                : null;
        String categoryError = category == null ? "A spare part category is required." : null;
        String compatibleDevicesError = compatibleDevices.length() > 100
                ? "Compatible devices cannot exceed 100 characters."
                : null;

        partNameField.setErrorMessage(nameError);
        categorySelect.setError(categoryError);
        compatibleDeviceField.setErrorMessage(compatibleDevicesError);

        BigDecimal unitPrice = parseUnitPrice();
        Integer stockQuantity = parseNonNegativeInteger(stockQuantityField, "Stock quantity");
        Integer reorderLevel = parseNonNegativeInteger(reorderLevelField, "Reorder level");

        if (nameError != null || categoryError != null || compatibleDevicesError != null
                || unitPrice == null || stockQuantity == null || reorderLevel == null) {
            return null;
        }

        return new SpareParts(id, name, category, compatibleDevices.isEmpty() ? null : compatibleDevices,
                unitPrice, stockQuantity, reorderLevel);
    }

    private BigDecimal parseUnitPrice() {
        String value = unitPriceField.getInputValue().trim();
        if (value.isEmpty()) {
            unitPriceField.setErrorMessage("Unit price is required.");
            return null;
        }

        try {
            BigDecimal unitPrice = new BigDecimal(value);
            if (unitPrice.signum() < 0 || unitPrice.scale() > 2 || unitPrice.precision() - unitPrice.scale() > 8) {
                unitPriceField.setErrorMessage("Unit price must be non-negative and fit within 10 digits and 2 decimal places.");
                return null;
            }
            return unitPrice;
        } catch (NumberFormatException _) {
            unitPriceField.setErrorMessage("Enter a valid unit price.");
            return null;
        }
    }

    private Integer parseNonNegativeInteger(InputField field, String label) {
        String value = field.getInputValue().trim();
        if (value.isEmpty()) {
            field.setErrorMessage(label + " is required.");
            return null;
        }

        try {
            int quantity = Integer.parseInt(value);
            if (quantity < 0) {
                field.setErrorMessage(label + " must be a non-negative whole number.");
                return null;
            }
            return quantity;
        } catch (NumberFormatException _) {
            field.setErrorMessage(label + " must be a non-negative whole number.");
            return null;
        }
    }

    private void clearFormErrors() {
        partNameField.clearError();
        categorySelect.clearError();
        compatibleDeviceField.clearError();
        unitPriceField.clearError();
        stockQuantityField.clearError();
        reorderLevelField.clearError();
    }

    private boolean handleSaveResult(Result<SpareParts> result) {
        showResult(result);
        return result.isSuccess();
    }

    private void showResult(Result<?> result) {
        AlertMessage.Type type = result.isSuccess() ? AlertMessage.Type.SUCCESS : AlertMessage.Type.ERROR;
        root.fireEvent(new NotificationEvent(new Notification(result.message(), result.description(), type)));
    }

    private void refreshSpareParts() {
        if (pagination.getCurrentPage() == 1) {
            loadSpareParts();
        } else {
            pagination.setCurrentPage(1);
        }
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
        return part.getFormattedId() + " • " + part.getCategory().getName();
    }

    private record SparePartPageResult(long totalSpareParts, List<SpareParts> spareParts) {
    }
}