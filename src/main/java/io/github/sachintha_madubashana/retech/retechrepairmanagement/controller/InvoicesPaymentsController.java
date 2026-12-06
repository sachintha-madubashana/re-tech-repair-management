package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.DropdownSelect;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.InputField;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataColumn;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataTable;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class InvoicesPaymentsController {

    private static final NumberFormat CURRENCY_FORMAT = createCurrencyFormat();
    private static final List<InvoiceItem> INVOICE_ITEMS = List.of(
            new InvoiceItem("iPhone 13 OLED Display", 1, new BigDecimal("42500")),
            new InvoiceItem("USB-C Charging Port", 1, new BigDecimal("1850"))
    );

    private final List<RepairOption> readyRepairs = List.of(
            new RepairOption("REP-1022 — M. Rizwan — Samsung Galaxy S22", "M. Rizwan", "+94 76 552 1890", "Samsung Galaxy S22", "Battery drains quickly", "REP-1022", "Ready for Collection"),
            new RepairOption("REP-1024 — Kasun Perera — iPhone 13 Pro", "Kasun Perera", "+94 77 512 3480", "iPhone 13 Pro", "Screen replacement", "REP-1024", "Ready for Collection"),
            new RepairOption("REP-1026 — Nethmi Silva — Dell Inspiron 15", "Nethmi Silva", "+94 71 223 4578", "Dell Inspiron 15", "Laptop does not power on", "REP-1026", "Ready for Collection")
    );

    @FXML
    private DropdownSelect<RepairOption> repairDropdown;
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
    private void initialize() {
        setDropdownData();
        generateInvoiceItemsTable();
        setInitialValues();
        configurePaymentMethod();
        configureInputListeners();
        updateInvoiceTotals();
    }

    private void setDropdownData() {
        repairDropdown.getItems().setAll(readyRepairs);
        repairDropdown.setValue(readyRepairs.getFirst());
        repairDropdown.setOnSelectionChanged(event -> updateRepairDetails(repairDropdown.getValue()));
        updateRepairDetails(repairDropdown.getValue());
    }

    private void generateInvoiceItemsTable() {
        DataTable<InvoiceItem> table = new DataTable<>();
        table.addColumns(
                DataColumn.<InvoiceItem, String>of("DESCRIPTION", InvoiceItem::description)
                        .width(300).minWidth(140).sortable(false),
                DataColumn.<InvoiceItem, Integer>of("QTY", InvoiceItem::quantity)
                        .width(70).minWidth(50).alignment(Pos.CENTER).sortable(false),
                DataColumn.<InvoiceItem, String>of("UNIT PRICE", item -> formatCurrency(item.unitPrice()))
                        .width(130).minWidth(100).sortable(false),
                DataColumn.<InvoiceItem, String>of("LINE TOTAL", item -> formatCurrency(item.lineTotal()))
                        .width(140).minWidth(105).sortable(false)
        );
        table.setItems(FXCollections.observableArrayList(INVOICE_ITEMS));
        table.setPrefHeight(170.0);
        table.setMinHeight(150.0);
        table.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(table, Priority.NEVER);
        invoiceItemsTableContainer.getChildren().setAll(table);
    }

    private void setInitialValues() {
        serviceChargeField.setInputValue("6500");
        amountPaidField.setInputValue("60000");
        paymentInvoiceNumberLabel.setText("Invoice " + invoiceNumberLabel.getText());
    }

    private void configurePaymentMethod() {
        paymentMethodGroup.selectToggle(cashMethodButton);
        paymentMethodGroup.selectedToggleProperty().addListener((observable, oldToggle, newToggle) -> updatePaymentMethodView());
        updatePaymentMethodView();
    }

    private void configureInputListeners() {
        serviceChargeField.setOnInputChange((observable, oldValue, newValue) -> updateInvoiceTotals());
        amountPaidField.setOnInputChange((observable, oldValue, newValue) -> updatePaymentSummary());
    }

    private void updateRepairDetails(RepairOption repair) {
        if (repair == null) {
            return;
        }

        customerNameLabel.setText(repair.customerName());
        customerPhoneLabel.setText(repair.phoneNumber());
        deviceNameLabel.setText(repair.deviceName());
        deviceIssueLabel.setText(repair.issue());
        repairIdLabel.setText(repair.repairId());
        repairStatusLabel.setText(repair.status());
    }

    private void updateInvoiceTotals() {
        BigDecimal subtotal = INVOICE_ITEMS.stream()
                .map(InvoiceItem::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal grandTotal = subtotal.add(readAmount(serviceChargeField));

        partsSubtotalLabel.setText(formatCurrency(subtotal));
        grandTotalLabel.setText(formatCurrency(grandTotal));
        amountDueLabel.setText(formatCurrency(grandTotal));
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

        BigDecimal difference = readAmount(amountPaidField).subtract(readAmount(grandTotalLabel.getText()));
        boolean hasChange = difference.signum() >= 0;
        cashChangeTitleLabel.setText(hasChange ? "Change to Customer" : "Balance Remaining");
        cashChangeAmountLabel.setText(formatCurrency(difference.abs()));
        cashChangeSummary.getStyleClass().remove("payment-balance-summary");
        if (!hasChange) {
            cashChangeSummary.getStyleClass().add("payment-balance-summary");
        }
    }

    @FXML
    private void handleGenerateInvoice() {
        Alert notice = new Alert(Alert.AlertType.INFORMATION);
        notice.setTitle("Sample invoice");
        notice.setHeaderText("UI preview only");
        notice.setContentText("This screen is using sample data. No payment or invoice was saved.");
        notice.showAndWait();
    }

    private BigDecimal readAmount(InputField field) {
        try {
            String value = field.getInputValue();
            return value == null || value.isBlank() ? BigDecimal.ZERO : new BigDecimal(value);
        } catch (NumberFormatException exception) {
            return BigDecimal.ZERO;
        }
    }

    private BigDecimal readAmount(String formattedAmount) {
        return new BigDecimal(formattedAmount.replace("LKR", "").replace(",", "").trim());
    }

    private String formatCurrency(BigDecimal amount) {
        return "LKR " + CURRENCY_FORMAT.format(amount);
    }

    private static NumberFormat createCurrencyFormat() {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.US);
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);
        return format;
    }

    private record InvoiceItem(String description, int quantity, BigDecimal unitPrice) {
        private BigDecimal lineTotal() {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }

    private record RepairOption(String displayName, String customerName, String phoneNumber, String deviceName,
                                String issue, String repairId, String status) {
        @Override
        public String toString() {
            return displayName;
        }
    }
}