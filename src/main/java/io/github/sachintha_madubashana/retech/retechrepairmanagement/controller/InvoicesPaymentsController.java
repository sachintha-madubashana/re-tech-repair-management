package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NotificationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.*;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.AppServices;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.CurrencyFormater;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertDialog;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertMessage;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.DropdownSelect;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.InputField;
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
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class InvoicesPaymentsController {
    private static final int REPAIR_PAGE_SIZE = 50;
    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private ObservableList<RepairRecord> repairsRecords;

    private ObservableList<SparePartAllocation> invoiceItems;
    private PaymentMethod cashPaymentMethod;
    private PaymentMethod cardPaymentMethod;
    private boolean allocationLoadFailed;
    private BigDecimal partsTotal = ZERO;
    private BigDecimal grandTotal = ZERO;

    @FXML
    private HBox root;
    @FXML
    private DropdownSelect<RepairRecord> repairDropdown;
    @FXML
    private VBox invoiceItemsTableContainer;
    @FXML
    private InputField serviceChargeField;
    @FXML
    private InputField amountPaidField;
    @FXML
    private Label invoiceNumberLabel;
    @FXML
    private Label paymentInvoiceNumberLabel;
    @FXML
    private Label customerNameLabel;
    @FXML
    private Label customerPhoneLabel;
    @FXML
    private Label deviceNameLabel;
    @FXML
    private Label deviceIssueLabel;
    @FXML
    private Label repairIdLabel;
    @FXML
    private Label repairStatusLabel;
    @FXML
    private Label partsSubtotalLabel;
    @FXML
    private Label grandTotalLabel;
    @FXML
    private Label amountDueLabel;
    @FXML
    private Label cashChangeTitleLabel;
    @FXML
    private Label cashChangeAmountLabel;
    @FXML
    private HBox cashChangeSummary;
    @FXML
    private ToggleGroup paymentMethodGroup;
    @FXML
    private ToggleButton cashMethodButton;
    @FXML
    private ToggleButton cardMethodButton;
    @FXML
    private Button generateInvoiceButton;

    @FXML
    private void initialize() {
        repairsRecords = FXCollections.observableArrayList();
        invoiceItems = FXCollections.observableArrayList();

        generateInvoiceItemsTable();
        setInitialValues();
        configureInputListeners();
        configurePaymentMethod();
        setDropdownData();
    }

    private void setDropdownData() {
        repairDropdown.setItems(repairsRecords);
        repairDropdown.setOnSelectionChanged(event -> {
            repairDropdown.clearError();
            updateRepairDetails(repairDropdown.getValue());
        });

        for (int page = 0; ; page++) {
            Result<List<RepairRecord>> result = AppServices.getInstance().getRepairRecordService()
                    .findByStatus(List.of(new RepairStatus("Ready for Collection")), page, REPAIR_PAGE_SIZE);
            if (result.isError() || result.data() == null) {
                showError("Unable to load repairs", result.message());
                generateInvoiceButton.setDisable(true);
                return;
            }

            List<RepairRecord> pageRecords = result.data();
            repairsRecords.addAll(pageRecords);
            if (pageRecords.size() < REPAIR_PAGE_SIZE) {
                break;
            }
        }

        if (repairsRecords.isEmpty()) {
            repairDropdown.setPromptText("No repairs ready for collection");
        }
    }

    private void generateInvoiceItemsTable() {
        DataTable<SparePartAllocation> table = new DataTable<>();
        table.addColumns(
                DataColumn.<SparePartAllocation, String>of("DESCRIPTION", item -> item.getSparePart() == null ? "—" : item.getSparePart().getName()).width(300).minWidth(140).sortable(false),
                DataColumn.of("QTY", SparePartAllocation::getQuantity).width(70).minWidth(50).alignment(Pos.CENTER).sortable(false),
                DataColumn.<SparePartAllocation, String>of("UNIT PRICE", item -> CurrencyFormater.formatAmount(amountOrZero(item.getRecordedUnitPrice()))).width(130).minWidth(100).sortable(false),
                DataColumn.<SparePartAllocation, String>of("LINE TOTAL", item -> CurrencyFormater.formatAmount(amountOrZero(item.getLineTotalPrice()))).width(140).minWidth(105).sortable(false)
        );
        table.setItems(invoiceItems);
        table.setPrefHeight(170.0);
        table.setMinHeight(150.0);
        table.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(table, Priority.NEVER);
        invoiceItemsTableContainer.getChildren().setAll(table);
    }

    private void setInitialValues() {
        serviceChargeField.setInputValue("0");
        amountPaidField.setInputValue("0");
        invoiceNumberLabel.setText("DRAFT");
        paymentInvoiceNumberLabel.setText("Invoice DRAFT");
        updateInvoiceTotals();
    }

    private void configurePaymentMethod() {
        Result<List<PaymentMethod>> result = AppServices.getInstance().getPaymentMethodService().findAll();
        if (result.isError() || result.data() == null) {
            cashMethodButton.setDisable(true);
            cardMethodButton.setDisable(true);
            generateInvoiceButton.setDisable(true);
            paymentMethodGroup.selectToggle(null);
            updatePaymentMethodView();
            showError("Unable to load payment methods", result.message());
            return;
        }

        cashPaymentMethod = findPaymentMethod(result.data(), "cash");
        cardPaymentMethod = findPaymentMethod(result.data(), "card");
        cashMethodButton.setDisable(cashPaymentMethod == null);
        cardMethodButton.setDisable(cardPaymentMethod == null);
        paymentMethodGroup.selectedToggleProperty().addListener((observable, oldToggle, newToggle) -> updatePaymentMethodView());

        if (cashPaymentMethod != null) {
            paymentMethodGroup.selectToggle(cashMethodButton);
        } else if (cardPaymentMethod != null) {
            paymentMethodGroup.selectToggle(cardMethodButton);
        } else {
            generateInvoiceButton.setDisable(true);
            showError("Payment methods are not configured", "Add Cash and Card payment methods before recording an invoice.");
        }
        updatePaymentMethodView();
    }

    private PaymentMethod findPaymentMethod(List<PaymentMethod> paymentMethods, String name) {
        return paymentMethods.stream()
                .filter(method -> method.getMethod() != null && method.getMethod().toLowerCase(Locale.ROOT).contains(name))
                .findFirst()
                .orElse(null);
    }

    private void configureInputListeners() {
        serviceChargeField.setOnInputChange((observable, oldValue, newValue) -> updateInvoiceTotals());
        amountPaidField.setOnInputChange((observable, oldValue, newValue) -> updatePaymentSummary());
    }

    private void updateRepairDetails(RepairRecord repair) {
        invoiceItems.clear();
        allocationLoadFailed = false;
        invoiceNumberLabel.setText("DRAFT");
        paymentInvoiceNumberLabel.setText("Invoice DRAFT");

        if (repair == null) {
            customerNameLabel.setText("—");
            customerPhoneLabel.setText("—");
            deviceNameLabel.setText("—");
            deviceIssueLabel.setText("—");
            repairIdLabel.setText("—");
            repairStatusLabel.setText("—");
            serviceChargeField.setInputValue("0");
            amountPaidField.setInputValue("0");
            updateInvoiceTotals();
            return;
        }

        customerNameLabel.setText(repair.getCustomer() == null ? "—" : textOrDash(repair.getCustomer().getName()));
        customerPhoneLabel.setText(repair.getCustomer() == null ? "—" : textOrDash(repair.getCustomer().getPhone()));
        deviceNameLabel.setText((textOrDash(repair.getBrand()) + " " + textOrDash(repair.getModel())).trim());
        deviceIssueLabel.setText(textOrDash(repair.getReportedFault()));
        repairIdLabel.setText(repair.getId() == null ? "—" : String.valueOf(repair.getId()));
        repairStatusLabel.setText(repair.getRepairStatus() == null ? "—" : textOrDash(repair.getRepairStatus().getStatus()));
        serviceChargeField.setInputValue(repair.getFinalServiceCharge() == null
                ? "0"
                : repair.getFinalServiceCharge().stripTrailingZeros().toPlainString());
        amountPaidField.setInputValue("0");

        if (repair.getId() != null) {
            Result<List<SparePartAllocation>> result = AppServices.getInstance().getSparePartAllocationService()
                    .findByRepairID(repair.getId());
            if (result.isSuccess() && result.data() != null) {
                invoiceItems.setAll(result.data());
            } else {
                allocationLoadFailed = true;
                showError("Unable to load invoice items", result.message());
            }
        }
        updateInvoiceTotals();
    }

    private String textOrDash(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }

    private BigDecimal amountOrZero(BigDecimal amount) {
        return amount == null ? ZERO : amount;
    }

    private void updateInvoiceTotals() {
        partsTotal = invoiceItems.stream()
                .map(item -> amountOrZero(item.getLineTotalPrice()))
                .reduce(ZERO, BigDecimal::add);
        BigDecimal serviceCharge = readAmount(serviceChargeField);
        grandTotal = partsTotal.add(serviceCharge == null ? ZERO : serviceCharge);

        partsSubtotalLabel.setText(CurrencyFormater.formatAmount(partsTotal));
        grandTotalLabel.setText(CurrencyFormater.formatAmount(grandTotal));
        amountDueLabel.setText(CurrencyFormater.formatAmount(grandTotal));
        updatePaymentSummary();
    }

    private void updatePaymentMethodView() {
        boolean cashPayment = paymentMethodGroup.getSelectedToggle() == cashMethodButton;
        cashChangeSummary.setVisible(cashPayment);
        cashChangeSummary.setManaged(cashPayment);
        updatePaymentSummary();
    }

    private void updatePaymentSummary() {
        if (cashChangeSummary == null || amountDueLabel == null) {
            return;
        }

        BigDecimal amountPaid = readAmount(amountPaidField);
        BigDecimal difference = (amountPaid == null ? ZERO : amountPaid).subtract(grandTotal);
        boolean hasChange = difference.signum() >= 0;
        cashChangeTitleLabel.setText(hasChange ? "Change to Customer" : "Balance Remaining");
        cashChangeAmountLabel.setText(CurrencyFormater.formatAmount(difference.abs()));
        cashChangeSummary.getStyleClass().remove("payment-balance-summary");
        if (!hasChange) {
            cashChangeSummary.getStyleClass().add("payment-balance-summary");
        }
    }

    @FXML
    private void handleGenerateInvoice() {
        repairDropdown.clearError();
        serviceChargeField.clearError();
        amountPaidField.clearError();

        RepairRecord repair = repairDropdown.getValue();
        if (repair == null) {
            repairDropdown.setError("Select a repair before saving an invoice.");
            return;
        }
        if (allocationLoadFailed) {
            showError("Invoice items unavailable", "Reload the repair items before saving this invoice.");
            return;
        }

        BigDecimal serviceCharge = readAmount(serviceChargeField);
        if (serviceCharge == null) {
            serviceChargeField.setErrorMessage("Enter a non-negative amount with up to two decimal places.");
            return;
        }

        BigDecimal amountPaid = readAmount(amountPaidField);
        if (amountPaid == null) {
            amountPaidField.setErrorMessage("Enter a non-negative amount with up to two decimal places.");
            return;
        }

        PaymentMethod paymentMethod = paymentMethodGroup.getSelectedToggle() == cashMethodButton
                ? cashPaymentMethod
                : paymentMethodGroup.getSelectedToggle() == cardMethodButton ? cardPaymentMethod : null;
        if (paymentMethod == null) {
            showError("Payment method required", "Select a configured payment method before saving.");
            return;
        }

        updateInvoiceTotals();
        if (amountPaid.compareTo(grandTotal) > 0 && paymentMethod == cardPaymentMethod) {
            amountPaidField.setErrorMessage("Amount paid cannot exceed the invoice total.");
            return;
        }

        User processedBy = AppServices.getInstance().getAuthenticationService().getAuthenticatedUser();
        if (processedBy == null) {
            showError("User session expired", "Sign in again before recording an invoice.");
            return;
        }

        if(amountPaid.compareTo(BigDecimal.ZERO) <= 0) {
            showError("Invalid amount", "Amount paid cannot be negative or zero. Please enter a valid amount before saving the invoice.");
            return;
        }

        AlertDialog alertDialog = new AlertDialog(root.getScene().getWindow())
                .setIcon(FontIcon.of(Feather.INFO))
                .setTitle("Confirm Invoice")
                .setDescription("Are you sure you want to record this invoice?")
                .setCancelText("Cancel")
                .setConfirmText("OK");
        boolean isUserConformed = alertDialog.showAndWait();
        if (!isUserConformed) {
            root.fireEvent(new NotificationEvent(new Notification("Invoice creation cancelled", "", AlertMessage.Type.INFO)));
            return;
        }

        Invoice invoice = new Invoice();
        invoice.setRepairRecord(repair);
        invoice.setProcessedBy(processedBy);
        invoice.setPartsTotal(partsTotal);
        invoice.setServiceCharge(serviceCharge);
        invoice.setGrandTotal(grandTotal);
        invoice.setAmountPaid(amountPaid);
        invoice.setBalance(grandTotal.subtract(amountPaid));
        invoice.setPaymentMethod(paymentMethod);

        Result<Invoice> result = AppServices.getInstance().getInvoiceService().add(invoice);
        if (result.isError() || result.data() == null) {
            showError(result.message(), result.description() == null ? result.message() : result.description());
            return;
        }

        String invoiceNumber = formatInvoiceNumber(result.data().getId());
        repairDropdown.clearSelection();
        repairsRecords.remove(repair);
        updateRepairDetails(null);
        invoiceNumberLabel.setText(invoiceNumber);
        paymentInvoiceNumberLabel.setText("Invoice " + invoiceNumber);
        showInformation("Invoice saved", "Invoice %s was saved and the repair was marked as collected. Invoice reporting can be added later.".formatted(invoiceNumber));
    }

    private BigDecimal readAmount(InputField field) {
        String value = field.getInputValue();
        if (value == null || value.isBlank()) {
            return ZERO;
        }

        if (!value.matches("\\d+(\\.\\d{1,2})?")) {
            return null;
        }
        return new BigDecimal(value);
    }

    @FXML
    private void handleClear() {
        repairDropdown.clearError();
        serviceChargeField.clearError();
        amountPaidField.clearError();
        repairDropdown.clearSelection();
        updateRepairDetails(null);
        if (cashPaymentMethod != null) {
            paymentMethodGroup.selectToggle(cashMethodButton);
        } else if (cardPaymentMethod != null) {
            paymentMethodGroup.selectToggle(cardMethodButton);
        }
    }

    private String formatInvoiceNumber(Integer invoiceId) {
        return invoiceId == null ? "INV—" : String.format(Locale.ROOT, "INV-%06d", invoiceId);
    }

    private void showError(String title, String message) {
        AlertDialog alertDialog = new AlertDialog(root.getScene().getWindow())
                .setIcon(FontIcon.of(Feather.ALERT_CIRCLE))
                .setTitle(title)
                .setDescription(message == null || message.isBlank() ? "The requested operation could not be completed." : message)
                .setCancelText("Cancel")
                .setConfirmText("OK");
        alertDialog.showAndWait();
    }

    private void showInformation(String title, String message) {
        AlertDialog alertDialog = new AlertDialog(root.getScene().getWindow())
                .setIcon(FontIcon.of(Feather.INFO))
                .setTitle(title)
                .setDescription(message)
                .setCancelText("Cancel")
                .setConfirmText("OK");
        alertDialog.showAndWait();
    }
}