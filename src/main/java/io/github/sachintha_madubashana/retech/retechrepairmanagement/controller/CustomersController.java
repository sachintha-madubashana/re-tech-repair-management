package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.DialogEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NotificationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Customer;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.DialogData;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Notification;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.AppServices;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.CustomerService;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.CustomerValidator;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.IdFormatter;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertDialog;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertMessage;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.InputField;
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

import java.util.List;

@Slf4j
public class CustomersController {

    private static final int PAGE_SIZE = 10;

    @FXML
    private HBox root;
    @FXML
    private VBox customerDetailsCard;
    @FXML
    private VBox customerTablePanel;
    @FXML
    private InputField customerIdField;
    @FXML
    private InputField fullNameField;
    @FXML
    private InputField emailField;
    @FXML
    private InputField mobileField;
    @FXML
    private InputField addressField;
    @FXML
    private InputField searchField;
    @FXML
    private Button mainButton;
    @FXML
    private Button searchButton;
    @FXML
    private Button clearButton;

    private final CustomerService customerService;
    private final ObservableList<Customer> customers = FXCollections.observableArrayList();

    private Pagination pagination;
    private Label paginationLabel;
    private String searchTerms = "";
    private boolean loadingCustomers;

    public CustomersController() {
        customerService = AppServices.getInstance().getCustomerService();
    }

    @FXML
    private void initialize() {
        refreshCustomerIdPreview();
        searchField.setOnInputChange((observable, oldValue, newValue) -> filterCustomers(newValue));
        generateCustomerTable();
        loadCustomers();

        mainButton.setOnAction(_ -> addCustomer());
        searchButton.setOnAction(_ -> searchCustomers());
        clearButton.setOnAction(_ -> clearCustomerForm());
    }

    // Creates the customer table and pagination UI
    private void generateCustomerTable() {
        DataTable<Customer> table = new DataTable<>();
        table.setMinHeight(360);

        table.addColumns(
                DataColumn.of("CUSTOMER ID", Customer::getFormattedId).width(120),
                DataColumn.of("FULL NAME", Customer::getName).width(180),
                DataColumn.of("EMAIL", Customer::getEmail).width(220),
                DataColumn.of("MOBILE", Customer::getPhone).width(140),
                DataColumn.of("ADDRESS", Customer::getAddress).width(250),
                DataColumn.actions("ACTION", this::customerActionCell).minWidth(120)
        );

        table.setItems(customers);

        pagination = new Pagination();
        pagination.currentPageProperty().addListener((observable, oldPage, newPage) -> loadCustomers());

        paginationLabel = new Label();
        paginationLabel.getStyleClass().add("text-caption");
        paginationLabel.setAlignment(Pos.CENTER_LEFT);
        paginationLabel.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(paginationLabel, Priority.ALWAYS);

        HBox paginationContainer = new HBox();
        paginationContainer.setAlignment(Pos.CENTER);
        paginationContainer.getChildren().addAll(paginationLabel, pagination);

        table.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(table, Priority.ALWAYS);
        customerTablePanel.setFillWidth(true);

        customerTablePanel.getChildren().setAll(table, paginationContainer);
    }

    // Creates edit and delete buttons for a customer row
    private TableCell<Customer, Customer> customerActionCell(TableColumn<Customer, Customer> column) {
        return new TableCell<>() {
            private final Button editButton = new Button();
            private final Button deleteButton = new Button();

            private final HBox container = new HBox(6, editButton);

            {
                editButton.setGraphic(new FontIcon(Feather.EDIT));
                deleteButton.setGraphic(new FontIcon(Feather.TRASH));

                editButton.getStyleClass().addAll("button", "button-outline", "button-sm");
                deleteButton.getStyleClass().addAll("button", "button-destructive", "button-sm");

                Tooltip editTooltip = new Tooltip("Edit Customer");
                editTooltip.setShowDelay(Duration.millis(300));
                editButton.setTooltip(editTooltip);

                container.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(Customer item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    editButton.setOnAction(event -> editCustomer(item));
                    deleteButton.setOnAction(event -> deleteCustomer(item));

                    setGraphic(container);
                }
            }
        };
    }

    // Searching methods
    private void filterCustomers(String searchText) {
        searchTerms = searchText;

        if (pagination.getCurrentPage() == 1) {
            loadCustomers();
        } else {
            pagination.setCurrentPage(1);
        }
    }

    // Loads the customer page asynchronously
    private void loadCustomers() {
        if (loadingCustomers) {
            return;
        }

        loadingCustomers = true;

        final int currentPage = pagination.getCurrentPage();
        final int pageIndex = currentPage - 1;

        Task<CustomerPageResult> loadTask = new Task<>() {
            @Override
            protected CustomerPageResult call() {
                long total = customerService.count(searchTerms);
                List<Customer> pageItems = customerService.find(searchTerms, pageIndex, PAGE_SIZE);
                return new CustomerPageResult(total, pageItems);
            }
        };

        loadTask.setOnSucceeded(event -> {
            try {
                CustomerPageResult result = loadTask.getValue();
                long totalCustomers = result.totalCustomers();
                List<Customer> pageCustomers = result.customers();

                long pageCount = totalCustomers == 0 ? 1 : (totalCustomers - 1) / PAGE_SIZE + 1;
                pagination.setPageCount((int) Math.min(pageCount, Integer.MAX_VALUE));
                customers.setAll(pageCustomers);

                long firstCustomer = pageCustomers.isEmpty() ? 0 : (long) pageIndex * PAGE_SIZE + 1;
                long lastCustomer = firstCustomer + pageCustomers.size() - 1;
                paginationLabel.setText("Showing %d-%d of %d customers".formatted(
                        firstCustomer, lastCustomer, totalCustomers));
            } finally {
                loadingCustomers = false;
            }
        });

        loadTask.setOnFailed(event -> {
            loadingCustomers = false;
            log.error("Failed to load customers.", loadTask.getException());
            paginationLabel.setText("Failed to load customers.");
        });

        Thread thread = new Thread(loadTask, "Load Customers Thread");
        thread.setDaemon(true);
        thread.start();
    }

    private void searchCustomers() {
        filterCustomers(searchField.getInputValue());
    }

    // Loads a customer's data into the form for editing
    private void editCustomer(Customer customer) {
        loadDataIntoInputs(customer);
        mainButton.setText("Update Customer");
        mainButton.setOnAction(_ -> updateCustomer(customer));
    }

    // Customer form actions
    private void addCustomer() {
        Customer customer = createCustomerFromForm(0);
        if (customer == null) {
            return;
        }

        root.fireEvent(new DialogEvent(new DialogData(
                AlertDialog.Type.PRIMARY,
                "Are you sure you want to add this customer?",
                "This action will add the customer to the system.",
                new FontIcon(Feather.USER_PLUS),
                "Add",
                "Cancel",
                () -> {
                    Result<Customer> result = customerService.register(customer);
                    if (!handleSaveResult(result)) {
                        return;
                    }

                    clearCustomerForm();
                },
                () -> {
                    root.fireEvent(new NotificationEvent(new Notification("Add canceled", "You have canceled the add process.", AlertMessage.Type.INFO)));
                })
        ));
    }

    private void updateCustomer(Customer customer) {
        Customer updatedCustomer = createCustomerFromForm(customer.getId());
        if (updatedCustomer == null) {
            return;
        }

        root.fireEvent(new DialogEvent(new DialogData(
                AlertDialog.Type.PRIMARY,
                "Are you sure you want to update this customer?",
                "This action will update the customer information in the system.",
                new FontIcon(Feather.EDIT),
                "Update",
                "Cancel",
                () -> {
                    Result<Customer> result = customerService.update(updatedCustomer);
                    if (!handleSaveResult(result)) {
                        return;
                    }

                    clearCustomerForm();
                },
                () -> {
                    root.fireEvent(new NotificationEvent(new Notification("Update canceled", "You have canceled the update process.", AlertMessage.Type.INFO)));
                })
        ));
    }

    private void deleteCustomer(Customer customer) {
        log.info("Customer delete action invoked.");
    }

    // Validates the form fields and creates a customer from their values
    private Customer createCustomerFromForm(int customerId) {
        clearErrors();

        String fullName = fullNameField.getInputValue();
        String email = emailField.getInputValue();
        String mobile = mobileField.getInputValue();
        String address = addressField.getInputValue();

        String nameError = CustomerValidator.validateName(fullName);
        String emailError = CustomerValidator.validateEmail(email);
        String phoneError = CustomerValidator.validatePhone(mobile);
        String addressError = CustomerValidator.validateAddress(address);

        fullNameField.setErrorMessage(nameError);
        emailField.setErrorMessage(emailError);
        mobileField.setErrorMessage(phoneError);
        addressField.setErrorMessage(addressError);

        if (nameError != null || emailError != null || phoneError != null || addressError != null) {
            return null;
        }

        return new Customer(customerId, fullName.trim(), email, mobile.trim(), address);
    }

    // Clears errors and reset to default state
    private void clearCustomerForm() {
        fullNameField.clear();
        emailField.clear();
        mobileField.clear();
        addressField.clear();
        refreshCustomerIdPreview();
        mainButton.setText("Add Customer");
        mainButton.setOnAction(_ -> addCustomer());
    }

    private void clearErrors() {
        fullNameField.clearError();
        emailField.clearError();
        mobileField.clearError();
        addressField.clearError();
    }

    // Helper methods
    private void refreshCustomerIdPreview() {
        customerIdField.setInputValue(IdFormatter.formatCustomer(customerService.getNextId()));
    }

    private void loadDataIntoInputs(Customer customer) {
        customerIdField.setInputValue(customer.getFormattedId());
        fullNameField.setInputValue(customer.getName());
        emailField.setInputValue(customer.getEmail());
        mobileField.setInputValue(customer.getPhone());
        addressField.setInputValue(customer.getAddress());
    }

    private boolean handleSaveResult(Result<Customer> result) {
        showResult(result);
        if (result.isError()) {
            return false;
        }

        loadCustomers();
        return true;
    }

    private void showResult(Result<?> result) {
        AlertMessage.Type type = result.isSuccess() ? AlertMessage.Type.SUCCESS : AlertMessage.Type.ERROR;
        root.fireEvent(new NotificationEvent(new Notification(result.message(), result.description(), type)));
    }

    // Holds the total count and customers for one page
    private record CustomerPageResult(long totalCustomers, List<Customer> customers) {
    }
}