package io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.Launcher;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairStatusCode;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class RepairDetail extends VBox {
    private final StringProperty repairNumber = new SimpleStringProperty(this, "repairNumber", "");
    private final StringProperty deviceName = new SimpleStringProperty(this, "deviceName", "");
    private final StringProperty customerDetails = new SimpleStringProperty(this, "customerDetails", "");
    private final StringProperty reportedFault = new SimpleStringProperty(this, "reportedFault", "");
    private final StringProperty status = new SimpleStringProperty(this, "status", RepairStatusCode.IN_PROGRESS.displayName());

    @FXML
    private Label repairNumberLabel;
    @FXML
    private Label deviceNameLabel;
    @FXML
    private Label customerDetailsLabel;
    @FXML
    private HBox statusBadge;
    @FXML
    private Region statusDot;
    @FXML
    private Label statusLabel;
    @FXML
    private Label reportedFaultLabel;
    @FXML
    private InputField diagnosisField;
    @FXML
    private InputField technicianNotesField;
    @FXML
    private InputField serviceChargeField;
    @FXML
    private DropdownSelect<String> statusSelect;
    @FXML
    private Button closeButton;
    @FXML
    private Button saveButton;

    public RepairDetail() {
        FXMLLoader loader = new FXMLLoader(Launcher.class.getResource("view/component/repair-detail.fxml"));
        loader.setRoot(this);
        loader.setController(this);

        try {
            loader.load();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load RepairDetail FXML.", e);
        }
    }

    @FXML
    private void initialize() {
        repairNumberLabel.textProperty().bind(repairNumber);
        deviceNameLabel.textProperty().bind(deviceName);
        customerDetailsLabel.textProperty().bind(customerDetails);
        reportedFaultLabel.textProperty().bind(reportedFault);
        statusLabel.textProperty().bind(status);

        updateStatusStyle(status.get());
        status.addListener((observable, oldValue, newValue) -> updateStatusStyle(newValue));

        diagnosisField.setLabelText("Diagnosis");
        diagnosisField.setInputType(InputField.InputType.TEXT_AREA);
        diagnosisField.setPromptText("Enter diagnosis");

        technicianNotesField.setLabelText("Technician Notes");
        technicianNotesField.setInputType(InputField.InputType.TEXT_AREA);
        technicianNotesField.setPromptText("Enter technician notes");

        serviceChargeField.setInputType(InputField.InputType.TEXT);
        serviceChargeField.setIconEnabled(false);
        serviceChargeField.setPromptText("Enter service charge");

        statusSelect.setLabelText("Update Repair Status");
        statusSelect.setItems(FXCollections.observableArrayList(Arrays.stream(RepairStatusCode.values())
                .map(RepairStatusCode::displayName)
                .toList()));
        statusSelect.valueProperty().addListener((observable, oldValue, newValue) -> setStatus(newValue));
        status.addListener((observable, oldValue, newValue) -> {
            String value = normalize(newValue);
            if (!Objects.equals(statusSelect.getValue(), value)) {
                statusSelect.setValue(value.isEmpty() ? null : value);
            }
        });
        statusSelect.setValue(status.get());
    }

    // Getters and Setters for properties
    public String getRepairNumber() {
        return repairNumber.get();
    }

    public void setRepairNumber(String value) {
        repairNumber.set(normalize(value));
    }

    public StringProperty repairNumberProperty() {
        return repairNumber;
    }

    public String getDeviceName() {
        return deviceName.get();
    }

    public void setDeviceName(String value) {
        deviceName.set(normalize(value));
    }

    public StringProperty deviceNameProperty() {
        return deviceName;
    }

    public String getCustomerDetails() {
        return customerDetails.get();
    }

    public void setCustomerDetails(String value) {
        customerDetails.set(normalize(value));
    }

    public StringProperty customerDetailsProperty() {
        return customerDetails;
    }

    public String getReportedFault() {
        return reportedFault.get();
    }

    public void setReportedFault(String value) {
        reportedFault.set(normalize(value));
    }

    public StringProperty reportedFaultProperty() {
        return reportedFault;
    }

    public String getStatus() {
        return status.get();
    }

    public void setStatus(String value) {
        status.set(normalize(value));
    }

    public StringProperty statusProperty() {
        return status;
    }

    public void setStatusOptions(List<String> options) {
        statusSelect.setItems(FXCollections.observableArrayList(Objects.requireNonNull(options)));
    }

    public void setEditableDetails(String diagnosis, String technicianNotes, String serviceCharge, String selectedStatus) {
        setDiagnosis(diagnosis);
        setTechnicianNotes(technicianNotes);
        setServiceCharge(serviceCharge);
        setStatus(selectedStatus);
    }

    public String getDiagnosis() {
        return diagnosisField.getInputValue();
    }

    public void setDiagnosis(String value) {
        diagnosisField.setInputValue(value);
    }

    public String getTechnicianNotes() {
        return technicianNotesField.getInputValue();
    }

    public void setTechnicianNotes(String value) {
        technicianNotesField.setInputValue(value);
    }

    public String getServiceCharge() {
        return serviceChargeField.getInputValue();
    }

    public void setServiceCharge(String value) {
        serviceChargeField.setInputValue(value);
    }

    public String getSelectedStatus() {
        return statusSelect.getValue();
    }

    public void setOnSave(Runnable action) {
        saveButton.setOnAction(action == null ? null : event -> action.run());
    }

    public void setOnClose(Runnable action) {
        closeButton.setOnAction(action == null ? null : event -> action.run());
    }

    public void setReadOnly(boolean readOnly) {
        diagnosisField.setDisable(readOnly);
        technicianNotesField.setDisable(readOnly);
        serviceChargeField.setDisable(readOnly);
        statusSelect.setDisable(readOnly);

        closeButton.setVisible(!readOnly);
        closeButton.setManaged(!readOnly);
        saveButton.setVisible(!readOnly);
        saveButton.setManaged(!readOnly);
    }

    // Helper method
    private void updateStatusStyle(String status) {
        statusLabel.getStyleClass().removeAll("received", "diagnosing", "in-progress", "ready-for-collection", "collected", "cancelled");
        statusDot.getStyleClass().removeAll("received", "diagnosing", "in-progress", "ready-for-collection", "collected", "cancelled");
        statusBadge.getStyleClass().removeAll("received", "diagnosing", "in-progress", "ready-for-collection", "collected", "cancelled");
        if (status != null) {
            String normalizedStatus = status.toLowerCase().replace(" ", "-");
            statusBadge.getStyleClass().add(normalizedStatus);
            statusLabel.getStyleClass().add(normalizedStatus);
            statusDot.getStyleClass().add(normalizedStatus);
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value;
    }
}