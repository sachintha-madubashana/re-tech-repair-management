package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.DropdownSelect;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.InputField;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

public class DeviceIntakeController {

    @FXML
    private InputField customerSearchField;
    @FXML
    private Button searchCustomerButton;
    @FXML
    private DropdownSelect<String> deviceTypeSelect;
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
    private DropdownSelect<String> technicianSelect;
    @FXML
    private InputField serviceChargeField;
    @FXML
    private Button clearFormButton;
    @FXML
    private Button registerRepairButton;

    @FXML
    private void initialize() {
        deviceTypeSelect.getItems().addAll("Smartphone", "Tablet", "Laptop", "Desktop", "Other");
        technicianSelect.getItems().addAll("Alex Morgan", "Jamie Lee", "Taylor Kim");
    }
}