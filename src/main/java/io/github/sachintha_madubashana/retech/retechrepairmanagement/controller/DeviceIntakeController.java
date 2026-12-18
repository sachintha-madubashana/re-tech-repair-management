package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.DialogEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NotificationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.*;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.*;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.IdFormatter;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.RepairRecordValidator;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.*;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import lombok.extern.slf4j.Slf4j;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Slf4j
public class DeviceIntakeController {
    private final AuthenticationService authenticationService = AppServices.getInstance().getAuthenticationService();
    private final DeviceTypeService deviceTypeService = AppServices.getInstance().getDeviceTypeService();
    private final RepairRecordService repairRecordService = AppServices.getInstance().getRepairRecordService();
    private final TechnicianService technicianService = AppServices.getInstance().getTechnicianService();

    private final AutocompletePopup<Customer> customerPopup = new AutocompletePopup<>();

    @FXML
    private VBox rootPane;
    @FXML
    private Label repairId;
    @FXML
    private InputField customerSearchField;
    @FXML
    private InputField customerIdField;
    @FXML
    private InputField customerNameField;
    @FXML
    private InputField customerMobileField;
    @FXML
    private Button searchCustomerButton;
    @FXML
    private DropdownSelect<DeviceType> deviceTypeSelect;
    @FXML
    private InputField brandField;
    @FXML
    private InputField modelField;
    @FXML
    private InputField serialNumberField;
    @FXML
    private InputField reportedFaultField;
    @FXML
    private InputField receivedDateField;
    @FXML
    private InputField estimatedCompletionField;
    @FXML
    private DropdownSelect<Technician> technicianSelect;
    @FXML
    private InputField serviceChargeField;
    @FXML
    private Button clearFormButton;
    @FXML
    private Button registerRepairButton;

    private Customer selectedCustomer;

    @FXML
    private void initialize() {
        loadDeviceTypes();
        loadTechnicians();
        refreshRepairId();

        clearFormButton.setOnAction(_ -> clearForm());
        registerRepairButton.setOnAction(_ -> registerRepair());
        searchCustomerButton.setOnAction(_ -> searchCustomer(customerSearchField.getInputValue()));

        initListener();
    }

    // Initializes event listeners for customer search field and popup
    private void initListener() {
        customerSearchField.setOnInputChange((obs, oldValue, newValue) -> {
            searchCustomer(newValue);
        });
        customerSearchField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                searchCustomer(customerSearchField.getInputValue());
            }
        });
        customerPopup.setOnSuggestionSelected(selectedItem -> {
            customerSearchField.setInputValue(selectedItem.toString());
            showSearchedResult(selectedItem);
        });
        customerSearchField.focusedProperty().addListener((observable, oldValue, isFocused) -> {
            if (Boolean.TRUE.equals(isFocused)) {
                customerPopup.showBelow(customerSearchField);
            }
        });
    }

    // Loads device types asynchronously
    private void loadDeviceTypes() {
        Task<List<DeviceType>> loadTask = new Task<>() {
            @Override
            protected List<DeviceType> call() {
                return deviceTypeService.findAll();
            }
        };

        loadTask.setOnSucceeded(event -> deviceTypeSelect.getItems().setAll(loadTask.getValue()));
        loadTask.setOnFailed(event -> {
            Throwable exception = loadTask.getException();
            log.error("Failed to load device types.", exception);
            fireNotification(
                    "Failed to load device types",
                    exception.getMessage(),
                    AlertMessage.Type.ERROR
            );
        });

        Thread thread = new Thread(loadTask, "Load Device Types Thread");
        thread.setDaemon(true);
        thread.start();
    }

    // Loads technicians asynchronously
    private void loadTechnicians() {
        Task<Result<List<Technician>>> loadTask = new Task<>() {
            @Override
            protected Result<List<Technician>> call() {
                return technicianService.findAll();
            }
        };

        loadTask.setOnSucceeded(event -> {
            Result<List<Technician>> result = loadTask.getValue();
            if (result.isSuccess() && result.data() != null) {
                technicianSelect.getItems().setAll(result.data());
            } else {
                fireNotification("Failed to load technicians", result.description(), AlertMessage.Type.ERROR);
            }
        });
        loadTask.setOnFailed(event -> {
            Throwable exception = loadTask.getException();
            log.error("Failed to load technicians.", exception);
            fireNotification(
                    "Failed to load technicians",
                    exception.getMessage(),
                    AlertMessage.Type.ERROR
            );
        });

        Thread thread = new Thread(loadTask, "Load Technicians Thread");
        thread.setDaemon(true);
        thread.start();
    }

    //Search
    private void searchCustomer(String searchTerm) {
        if (searchTerm.isEmpty()) {
            return;
        }
        List<Customer> customers = AppServices.getInstance().getCustomerService().find(searchTerm.trim(), 0, 100);
        if (!customers.isEmpty()) {
            customerPopup.setSuggestions(customers);
            customerPopup.showBelow(customerSearchField);
        }
    }

    // Saves the repair record after validating the form and showing a confirmation dialog
    private void registerRepair() {
        RepairRecord repairRecord = createRepairRecordFromForm();
        if (repairRecord == null) {
            return;
        }

        rootPane.fireEvent(new DialogEvent(new DialogData(
                AlertDialog.Type.PRIMARY,
                "Confirm Repair Registration",
                "Register repair " + repairId.getText() + " for "
                        + (selectedCustomer == null ? "the selected customer" : selectedCustomer.getName()) + "?",
                new FontIcon(Feather.CHECK_CIRCLE),
                "Register Repair",
                "Cancel",
                () -> {
                    Result<RepairRecord> result = repairRecordService.register(repairRecord);
                    showResult(result);
                    if (result.isSuccess()) {
                        clearForm();
                    }
                },
                () -> fireNotification("Registration canceled", "Repair registration was canceled.", AlertMessage.Type.INFO)
        )));
    }

    // Helper methods
    private RepairRecord createRepairRecordFromForm() {
        clearRegistrationErrors();

        String brand = brandField.getInputValue();
        String model = modelField.getInputValue();
        String serialNumber = serialNumberField.getInputValue();
        String reportedFault = reportedFaultField.getInputValue();
        String serviceCharge = serviceChargeField.getInputValue().trim();
        DeviceType deviceType = deviceTypeSelect.getValue();
        Technician technician = technicianSelect.getValue();
        LocalDate receivedDate = receivedDateField.getDateValue();
        LocalDate estimatedCompletionDate = estimatedCompletionField.getDateValue();

        String customerError = selectedCustomer == null ? "A customer is required." : null;
        String deviceTypeError = deviceType == null ? "Select a device type." : null;
        String technicianError = technician == null ? "Select a technician." : null;
        String brandError = RepairRecordValidator.validateRequiredText(brand, "Brand", 50);
        String modelError = RepairRecordValidator.validateRequiredText(model, "Model", 50);
        String serialNumberError = RepairRecordValidator.validateOptionalText(serialNumber, "Serial number", 50);
        String reportedFaultError = RepairRecordValidator.validateRequiredText(reportedFault, "Reported fault");
        String estimatedCompletionDateError = receivedDate != null && estimatedCompletionDate != null
                && estimatedCompletionDate.isBefore(receivedDate)
                ? "Estimated completion date cannot be before the received date."
                : null;

        BigDecimal estimatedServiceCharge = null;
        String serviceChargeError = null;
        if (!serviceCharge.isEmpty()) {
            try {
                estimatedServiceCharge = new BigDecimal(serviceCharge);
                if (RepairRecordValidator.isNegative(estimatedServiceCharge)) {
                    serviceChargeError = "Service charges cannot be negative.";
                }
            } catch (NumberFormatException _) {
                serviceChargeError = "Enter a valid service charge.";
            }
        }

        customerSearchField.setErrorMessage(customerError);
        deviceTypeSelect.setError(deviceTypeError);
        technicianSelect.setError(technicianError);
        brandField.setErrorMessage(brandError);
        modelField.setErrorMessage(modelError);
        serialNumberField.setErrorMessage(serialNumberError);
        reportedFaultField.setErrorMessage(reportedFaultError);
        estimatedCompletionField.setErrorMessage(estimatedCompletionDateError);
        serviceChargeField.setErrorMessage(serviceChargeError);

        if (customerError != null || deviceTypeError != null || technicianError != null
                || brandError != null || modelError != null || serialNumberError != null
                || reportedFaultError != null || estimatedCompletionDateError != null
                || serviceChargeError != null) {
            return null;
        }

        return new RepairRecord(
                null,
                selectedCustomer,
                authenticationService.getAuthenticatedUser(),
                deviceType,
                brand.trim(),
                model.trim(),
                serialNumber == null || serialNumber.isBlank() ? null : serialNumber.trim(),
                reportedFault.trim(),
                null,
                null,
                technician,
                receivedDate,
                estimatedCompletionDate,
                estimatedServiceCharge,
                null,
                RepairStatusCode.RECEIVED.toRepairStatus()
        );
    }

    private void refreshRepairId() {
        repairId.setText(IdFormatter.formatRepair(repairRecordService.getNextId()));
    }

    private void showSearchedResult(Customer customer) {
        if (customer != null) {
            this.selectedCustomer = customer;
            customerIdField.setInputValue(String.valueOf(customer.getId()));
            customerNameField.setInputValue(customer.getName());
            customerMobileField.setInputValue(customer.getPhone());
        }
    }

    private void showResult(Result<?> result) {
        fireNotification(result.message(), result.description(), result.isSuccess()
                ? AlertMessage.Type.SUCCESS
                : AlertMessage.Type.ERROR);
    }

    private void fireNotification(String title, String message, AlertMessage.Type type) {
        rootPane.fireEvent(new NotificationEvent(new Notification(title, message, type)));
    }

    // Clears errors and reset to default state
    private void clearRegistrationErrors() {
        customerSearchField.clearError();
        brandField.clearError();
        modelField.clearError();
        serialNumberField.clearError();
        reportedFaultField.clearError();
        estimatedCompletionField.clearError();
        serviceChargeField.clearError();
        deviceTypeSelect.clearError();
        technicianSelect.clearError();
    }

    private void clearForm() {
        selectedCustomer = null;
        customerSearchField.clear();
        customerIdField.clear();
        customerNameField.clear();
        customerMobileField.clear();
        clearRegistrationErrors();
        deviceTypeSelect.clearSelection();
        deviceTypeSelect.clearError();
        brandField.clear();
        modelField.clear();
        serialNumberField.clear();
        reportedFaultField.clear();
        receivedDateField.clear();
        receivedDateField.setDateValue(null);
        estimatedCompletionField.clear();
        estimatedCompletionField.setDateValue(null);
        technicianSelect.clearSelection();
        technicianSelect.clearError();
        serviceChargeField.clear();
        refreshRepairId();
    }
}