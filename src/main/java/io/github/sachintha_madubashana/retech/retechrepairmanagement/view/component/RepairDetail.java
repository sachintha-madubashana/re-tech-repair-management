package io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.Launcher;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Invoice;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairRecord;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class RepairDetail extends VBox {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.ENGLISH);
    private static final List<String> STATUS_STYLE_CLASSES = List.of("received", "diagnosing", "in-progress", "ready-for-collection", "collected", "cancelled");

    @FXML
    private Label repairNumberLabel;
    @FXML
    private Label deviceNameLabel;
    @FXML
    private HBox statusBadge;
    @FXML
    private Region statusDot;
    @FXML
    private Label statusLabel;
    @FXML
    private Label customerNameLabel;
    @FXML
    private Label customerEmailLabel;
    @FXML
    private Label customerPhoneLabel;
    @FXML
    private Label customerAddressLabel;
    @FXML
    private Label createdByLabel;
    @FXML
    private Label deviceTypeLabel;
    @FXML
    private Label brandLabel;
    @FXML
    private Label modelLabel;
    @FXML
    private Label serialNumberLabel;
    @FXML
    private Label technicianLabel;
    @FXML
    private Label receivedDateLabel;
    @FXML
    private Label estimatedCompletionDateLabel;
    @FXML
    private Label estimatedServiceChargeLabel;
    @FXML
    private Label finalServiceChargeLabel;
    @FXML
    private Label reportedFaultLabel;
    @FXML
    private Label diagnosisLabel;
    @FXML
    private Label technicianNotesLabel;
    @FXML
    private VBox invoiceDetails;
    @FXML
    private Label invoiceMessageLabel;
    @FXML
    private Label invoiceNumberLabel;
    @FXML
    private Label invoiceDateLabel;
    @FXML
    private Label processedByLabel;
    @FXML
    private Label paymentMethodLabel;
    @FXML
    private Label partsTotalLabel;
    @FXML
    private Label invoiceServiceChargeLabel;
    @FXML
    private Label grandTotalLabel;
    @FXML
    private Label amountPaidLabel;
    @FXML
    private Label balanceLabel;
    @FXML
    private Button viewInvoiceButton;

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

    public void setRepairRecord(RepairRecord repair) {
        Objects.requireNonNull(repair, "repair must not be null");
        repairNumberLabel.setText(repair.getId() == null ? "—" : repair.getFormattedId());
        deviceNameLabel.setText(joinNonBlank(
                repair.getDeviceType() == null ? null : repair.getDeviceType().getType(),
                repair.getBrand(), repair.getModel()));
        setStatus(repair.getRepairStatus() == null ? null : repair.getRepairStatus().getStatus());

        var customer = repair.getCustomer();
        customerNameLabel.setText(valueOrDash(customer == null ? null : customer.getName()));
        customerEmailLabel.setText(valueOrDash(customer == null ? null : customer.getEmail()));
        customerPhoneLabel.setText(valueOrDash(customer == null ? null : customer.getPhone()));
        customerAddressLabel.setText(valueOrDash(customer == null ? null : customer.getAddress()));
        createdByLabel.setText(valueOrDash(repair.getCreatedBy() == null ? null : repair.getCreatedBy().username()));

        deviceTypeLabel.setText(valueOrDash(repair.getDeviceType() == null ? null : repair.getDeviceType().getType()));
        brandLabel.setText(valueOrDash(repair.getBrand()));
        modelLabel.setText(valueOrDash(repair.getModel()));
        serialNumberLabel.setText(valueOrDash(repair.getSerialNumber()));
        technicianLabel.setText(valueOrDash(repair.getTechnician() == null ? null : repair.getTechnician().getName()));
        receivedDateLabel.setText(repair.getReceivedDate() == null ? "—" : DATE_FORMAT.format(repair.getReceivedDate()));
        estimatedCompletionDateLabel.setText(repair.getEstimatedCompletionDate() == null ? "—" : DATE_FORMAT.format(repair.getEstimatedCompletionDate()));
        estimatedServiceChargeLabel.setText(formatAmount(repair.getEstimatedServiceCharge()));
        finalServiceChargeLabel.setText(formatAmount(repair.getFinalServiceCharge()));
        reportedFaultLabel.setText(valueOrDash(repair.getReportedFault()));
        diagnosisLabel.setText(valueOrDash(repair.getDiagnosis()));
        technicianNotesLabel.setText(valueOrDash(repair.getTechnicianNotes()));
    }

    public void setInvoice(Invoice invoice) {
        boolean hasInvoice = invoice != null;
        invoiceMessageLabel.setVisible(!hasInvoice);
        invoiceMessageLabel.setManaged(!hasInvoice);
        invoiceDetails.setVisible(hasInvoice);
        invoiceDetails.setManaged(hasInvoice);
        viewInvoiceButton.setVisible(hasInvoice);
        viewInvoiceButton.setManaged(hasInvoice);
        if (!hasInvoice) {
            return;
        }

        invoiceNumberLabel.setText(invoice.getId() == null ? "—" : invoice.getFormattedId());
        invoiceDateLabel.setText(invoice.getInvoiceDate() == null ? "—" : DATE_TIME_FORMAT.format(invoice.getInvoiceDate()));
        processedByLabel.setText(valueOrDash(invoice.getProcessedBy() == null ? null : invoice.getProcessedBy().username()));
        paymentMethodLabel.setText(valueOrDash(invoice.getPaymentMethod() == null ? null : invoice.getPaymentMethod().getMethod()));
        partsTotalLabel.setText(formatAmount(invoice.getPartsTotal()));
        invoiceServiceChargeLabel.setText(formatAmount(invoice.getServiceCharge()));
        grandTotalLabel.setText(formatAmount(invoice.getGrandTotal()));
        amountPaidLabel.setText(formatAmount(invoice.getAmountPaid()));
        balanceLabel.setText(formatAmount(invoice.getBalance()));
    }

    public void setOnViewInvoice(Runnable action) {
        viewInvoiceButton.setOnAction(action == null ? null : event -> action.run());
    }

    private void setStatus(String status) {
        String displayStatus = valueOrDash(status);
        statusLabel.setText(displayStatus);
        statusLabel.getStyleClass().removeAll(STATUS_STYLE_CLASSES);
        statusDot.getStyleClass().removeAll(STATUS_STYLE_CLASSES);
        statusBadge.getStyleClass().removeAll(STATUS_STYLE_CLASSES);
        if (status != null && !status.isBlank()) {
            String styleClass = status.toLowerCase().replace(" ", "-");
            statusBadge.getStyleClass().add(styleClass);
            statusLabel.getStyleClass().add(styleClass);
            statusDot.getStyleClass().add(styleClass);
        }
    }

    private String formatAmount(BigDecimal amount) {
        return amount == null ? "—" : "LKR " + amount.toPlainString();
    }

    private String valueOrDash(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }

    private String joinNonBlank(String... values) {
        return Stream.of(values)
                .filter(value -> value != null && !value.isBlank())
                .collect(Collectors.joining(" "));
    }
}