package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NotificationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Customer;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Notification;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.AppServices;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.CustomerService;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.CustomerValidator;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertMessage;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.InputField;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.Pagination;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataColumn;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataTable;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.List;

public class CustomersController {
    private final CustomerService customerService = AppServices.getInstance().getCustomerService();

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

    private ObservableList<Customer> customers;

    private FilteredList<Customer> filteredCustomers;

    @FXML
    private void initialize() {
        customers = FXCollections.observableArrayList(customerService.find(List.of(), 0, Integer.MAX_VALUE));
        filteredCustomers = new FilteredList<>(customers, customer -> true);

        customerIdField.setInputValue(customerService.formatCustomerId(customerService.getNextId()));
        searchField.setOnInputChange((observable, oldValue, newValue) -> filterCustomers(newValue));
        generateCustomerTable();
    }

    private void generateCustomerTable() {
        DataTable<Customer> table = new DataTable<>();
        table.setMinHeight(360);

        table.addColumns(
                DataColumn.of("CUSTOMER ID", (Customer customer) -> customerService.formatCustomerId(customer.getId())).width(120),
                DataColumn.of("FULL NAME", Customer::getName).width(180),
                DataColumn.of("EMAIL", Customer::getEmail).width(220),
                DataColumn.of("MOBILE", Customer::getPhone).width(140),
                DataColumn.of("ADDRESS", Customer::getAddress).width(250),
                DataColumn.actions("ACTION", this::customerActionCell).minWidth(120)
        );

        table.setItems(filteredCustomers);

        Pagination pagination = new Pagination(10);

        Label paginationLabel = new Label();
        paginationLabel.textProperty().bind(Bindings.size(filteredCustomers).asString("%d customers shown"));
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

    @FXML
    private void searchCustomers() {
        filterCustomers(searchField.getInputValue());
    }

    @FXML
    private void addCustomer() {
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
            return;
        }

        Customer customer = new Customer(0, fullName.trim(), email.trim(), mobile.trim(), address.trim());
        Result<Customer> result = customerService.register(customer);
        if (result.isError()) {
            showResult(result);
            return;
        }

        showResult(result);
        clearCustomerForm();
    }

    private void clearErrors() {
        fullNameField.clearError();
        emailField.clearError();
        mobileField.clearError();
        addressField.clearError();
    }

    @FXML
    private void clearCustomerForm() {
        fullNameField.clear();
        emailField.clear();
        mobileField.clear();
        addressField.clear();
        customerIdField.setInputValue(customerService.formatCustomerId(customerService.getNextId()));
    }

    private void filterCustomers(String searchText) {
        String query = searchText == null ? "" : searchText.trim();
        List<String> searchTerms = query.isEmpty() ? List.of() : List.of(query.split("\\s+"));
        customers.setAll(customerService.find(searchTerms, 0, Integer.MAX_VALUE));
    }

    private void showResult(Result<?> result) {
        AlertMessage.Type type = result.isSuccess() ? AlertMessage.Type.SUCCESS : AlertMessage.Type.ERROR;
        root.fireEvent(new NotificationEvent(new Notification(result.message(), result.description(), type)));
    }

    private TableCell<Customer, Customer> customerActionCell(TableColumn<Customer, Customer> column) {
        return new TableCell<>() {
            private final Button editButton = new Button();
            private final Button deleteButton = new Button();

            private final HBox container = new HBox(6, editButton, deleteButton);

            {
                editButton.setGraphic(new FontIcon(Feather.EDIT));
                deleteButton.setGraphic(new FontIcon(Feather.TRASH));

                editButton.getStyleClass().addAll("button", "button-outline", "button-sm");
                deleteButton.getStyleClass().addAll("button", "button-destructive", "button-sm");

                container.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(Customer item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    editButton.setOnAction(event -> System.out.println("Edit customer: " + customerService.formatCustomerId(item.getId())));
                    deleteButton.setOnAction(event -> System.out.println("Delete customer: " + customerService.formatCustomerId(item.getId())));

                    setGraphic(container);
                }
            }
        };
    }
}