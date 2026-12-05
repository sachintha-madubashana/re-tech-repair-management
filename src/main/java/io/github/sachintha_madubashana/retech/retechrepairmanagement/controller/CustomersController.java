package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NotificationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Customer;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Notification;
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

import java.util.Locale;

public class CustomersController {

    @FXML
    private HBox root;

    @FXML
    private VBox customerDetailsCard;

    @FXML
    private VBox customerTablePanel;

    private ObservableList<Customer> customers;
    private FilteredList<Customer> filteredCustomers;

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
    private void initialize() {
        customers = FXCollections.observableArrayList(
                new Customer(1, "John Doe", "john.doe@example.com", "555-0101", "12 Oak Street, Springfield"),
                new Customer(2, "Jane Smith", "jane.smith@example.com", "555-0102", "48 Pine Avenue, Fairview"),
                new Customer(3, "Alice Johnson", "alice.johnson@example.com", "555-0103", "9 Lake Road, Madison"),
                new Customer(4, "Bob Brown", "bob.brown@example.com", "555-0104", "75 Cedar Lane, Riverton"),
                new Customer(5, "Charlie Davis", "charlie.davis@example.com", "555-0105", "21 Maple Drive, Georgetown"),
                new Customer(6, "David Evans", "david.evans@example.com", "555-0106", "5 Birch Court, Oakdale"),
                new Customer(7, "Eve Foster", "eve.foster@example.com", "555-0107", "33 Willow Way, Brookside"),
                new Customer(8, "Frank Green", "frank.green@example.com", "555-0108", "102 Hillcrest Road, Lakeside"),
                new Customer(9, "Grace Harris", "grace.harris@example.com", "555-0109", "16 Elm Street, Westfield"),
                new Customer(10, "Hank Irving", "hank.irving@example.com", "555-0110", "88 River Road, Ashton"),
                new Customer(11, "Ivy Johnson", "ivy.johnson@example.com", "555-0111", "4 Meadow Lane, Milton"),
                new Customer(12, "Jack King", "jack.king@example.com", "555-0112", "60 Park Avenue, Kingsley"),
                new Customer(13, "Karen Lee", "karen.lee@example.com", "555-0113", "17 Forest Drive, Northfield"),
                new Customer(14, "Leo Martin", "leo.martin@example.com", "555-0114", "29 Sunset Boulevard, Brighton"),
                new Customer(15, "Mia Nelson", "mia.nelson@example.com", "555-0115", "3 Cherry Street, Elmwood"),
                new Customer(16, "Nina Owens", "nina.owens@example.com", "555-0116", "51 Highland Avenue, Ashford"),
                new Customer(17, "Oscar Parker", "oscar.parker@example.com", "555-0117", "70 Valley Road, Cedarville"),
                new Customer(18, "Paula Quinn", "paula.quinn@example.com", "555-0118", "14 Garden Street, Rosewood"),
                new Customer(19, "Quinn Roberts", "quinn.roberts@example.com", "555-0119", "6 Coastline Drive, Bayview"),
                new Customer(20, "Ryan Scott", "ryan.scott@example.com", "555-0120", "39 Mountain Road, Pinecrest")
        );
        filteredCustomers = new FilteredList<>(customers, customer -> true);

        customerIdField.setInputValue(formatCustomerId(getNextCustomerId()));
        searchField.setOnInputChange((observable, oldValue, newValue) -> filterCustomers(newValue));
        generateCustomerTable();
    }

    private void generateCustomerTable() {
        DataTable<Customer> table = new DataTable<>();
        table.setMinHeight(360);

        table.addColumns(
                DataColumn.of("CUSTOMER ID", (Customer customer) -> formatCustomerId(customer.getId())).width(120),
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

        String fullName = fullNameField.getInputValue().trim();
        String email = emailField.getInputValue().trim();
        String mobile = mobileField.getInputValue().trim();
        String address = addressField.getInputValue().trim();

        if (fullName.isEmpty()) {
            fullNameField.setErrorMessage("Full name is required.");
            return;
        }

        if (email.isEmpty()) {
            emailField.setErrorMessage("Email is required.");
            return;
        }

        if (mobile.isEmpty()) {
            mobileField.setErrorMessage("Mobile number is required.");
            return;
        }

        if (address.isEmpty()) {
            addressField.setErrorMessage("Address is required.");
            return;
        }

        Customer customer = new Customer(getNextCustomerId(), fullName, email, mobile, address);
        customers.add(customer);

        root.fireEvent(new NotificationEvent(new Notification("Customer added", "Customer added successfully", AlertMessage.Type.SUCCESS)));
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
        customerIdField.setInputValue(formatCustomerId(getNextCustomerId()));
    }

    private void filterCustomers(String searchText) {
        String query = searchText == null ? "" : searchText.trim().toLowerCase(Locale.ROOT);
        filteredCustomers.setPredicate(customer -> query.isEmpty()
                || formatCustomerId(customer.getId()).toLowerCase(Locale.ROOT).contains(query)
                || containsIgnoreCase(customer.getName(), query)
                || containsIgnoreCase(customer.getEmail(), query)
                || containsIgnoreCase(customer.getPhone(), query)
                || containsIgnoreCase(customer.getAddress(), query));
    }

    private boolean containsIgnoreCase(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }

    private int getNextCustomerId() {
        return customers.stream()
                .mapToInt(Customer::getId)
                .max()
                .orElse(0) + 1;
    }

    private String formatCustomerId(int id) {
        return "CUS-%05d".formatted(id);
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
                    editButton.setOnAction(event -> System.out.println("Edit customer: " + formatCustomerId(item.getId())));
                    deleteButton.setOnAction(event -> System.out.println("Delete customer: " + formatCustomerId(item.getId())));

                    setGraphic(container);
                }
            }
        };
    }
}