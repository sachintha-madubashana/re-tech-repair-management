package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.DeviceType;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Technician;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.AppServices;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.RepairRecordService;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.DropdownSelect;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.InputField;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class DeviceIntakeController {
    private final RepairRecordService repairRecordService = AppServices.getInstance().getRepairRecordService();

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

    @FXML
    private void initialize() {
        deviceTypeSelect.getItems().addAll(AppServices.getInstance().getDeviceTypeService().findAll());
        technicianSelect.getItems().addAll(AppServices.getInstance().getTechnicianService().findAll());
        refreshRepairId();
        clearFormButton.setOnAction(_ -> clearForm());
    }

    private void refreshRepairId() {
        repairId.setText("REP-" + repairRecordService.getNextId());
    }

    private void clearForm() {
        customerSearchField.clear();
        customerIdField.clear();
        customerNameField.clear();
        customerMobileField.clear();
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