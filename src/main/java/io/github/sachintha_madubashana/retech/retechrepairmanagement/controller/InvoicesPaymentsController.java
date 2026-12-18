package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NotificationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.*;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.AppServices;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.RepairRecordService;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.SparePartAllocationService;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.CurrencyFormater;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.IdFormatter;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertDialog;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertMessage;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.DropdownSelect;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.InputField;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataColumn;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataTable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.view.JasperViewer;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import javax.swing.*;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
public class InvoicesPaymentsController {
    private static final int REPAIR_PAGE_SIZE = 50;
    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final String INVOICE_REPORT_RESOURCE = "/io/github/sachintha_madubashana/retech/retechrepairmanagement/report/re_tech_invoice.jasper";
    private final RepairRecordService repairRecordService = AppServices.getInstance().getRepairRecordService();
    private final SparePartAllocationService sparePartAllocationService = AppServices.getInstance().getSparePartAllocationService();
    private final ObservableList<RepairRecord> repairsRecords = FXCollections.observableArrayList();
    private final ObservableList<SparePartAllocation> invoiceItems = FXCollections.observableArrayList();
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
    private Button clearButton;
    private PaymentMethod cashPaymentMethod;
    private PaymentMethod cardPaymentMethod;
    private boolean allocationLoadFailed;
    private boolean isLoadingRepairRecords = true;
    private boolean isLoadingPaymentMethods = true;
    private boolean isLoadingInvoiceItems;
    private boolean isInvoiceItemReloadPending;
    private boolean repairLoadFailed;
    private boolean paymentMethodLoadFailed;
    private BigDecimal partsTotal = ZERO;
    private BigDecimal grandTotal = ZERO;

    @FXML
    private void initialize() {
        generateInvoiceItemsTable();
        setInitialValues();
        configureInputListeners();
        configurePaymentMethod();
        setDropdownData();

        generateInvoiceButton.setOnAction(event -> handleGenerateInvoice());
        clearButton.setOnAction(event -> handleClear());
    }

    private void configureInputListeners() {
        serviceChargeField.setOnInputChange((observable, oldValue, newValue) -> updateInvoiceTotals());
        amountPaidField.setOnInputChange((observable, oldValue, newValue) -> updatePaymentSummary());
    }

    // Repairs ready for collection dropdown
    private void setDropdownData() {
        repairDropdown.setItems(repairsRecords);
        repairDropdown.setOnSelectionChanged(event -> {
            repairDropdown.clearError();
            updateRepairDetails(repairDropdown.getValue());
        });

        loadReadyRepairs();
    }

    // Loads repairs ready for collection asynchronously
    private void loadReadyRepairs() {
        repairDropdown.setDisable(true);
        Task<List<RepairRecord>> loadTask = new Task<>() {
            @Override
            protected List<RepairRecord> call() {
                Result<List<RepairRecord>> result = repairRecordService.findByStatus(List.of(RepairStatusCode.READY_FOR_COLLECTION.toRepairStatus()), 0, REPAIR_PAGE_SIZE);
                if (result.isError() || result.data() == null) {
                    throw new IllegalStateException(Objects.toString(result.message(), "Unable to load repairs."));
                }

                return result.data();
            }
        };

        loadTask.setOnSucceeded(event -> {
            isLoadingRepairRecords = false;
            repairDropdown.setDisable(false);
            repairsRecords.setAll(loadTask.getValue());
            if (repairsRecords.isEmpty()) {
                repairDropdown.setPromptText("No repairs ready for collection");
            }
            updateGenerateInvoiceButtonState();
        });

        loadTask.setOnFailed(event -> {
            isLoadingRepairRecords = false;
            repairLoadFailed = true;
            repairDropdown.setDisable(false);
            Throwable exception = loadTask.getException();
            log.error("Failed to load repairs for invoice creation.", exception);
            updateGenerateInvoiceButtonState();
            showError("Unable to load repairs", Objects.toString(
                    exception == null ? null : exception.getMessage(), "Unable to load repairs."));
        });

        Thread thread = new Thread(loadTask, "Load Invoice Repairs Thread");
        thread.setDaemon(true);
        thread.start();
    }

    // Generates the invoice items table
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

    // Load Payment Methods
    private void configurePaymentMethod() {
        paymentMethodGroup.selectedToggleProperty().addListener((observable, oldToggle, newToggle) -> updatePaymentMethodView());
        cashMethodButton.setDisable(true);
        cardMethodButton.setDisable(true);
        generateInvoiceButton.setDisable(true);

        Task<Result<List<PaymentMethod>>> loadTask = new Task<>() {
            @Override
            protected Result<List<PaymentMethod>> call() {
                return AppServices.getInstance().getPaymentMethodService().findAll();
            }
        };

        loadTask.setOnSucceeded(event -> {
            isLoadingPaymentMethods = false;
            Result<List<PaymentMethod>> result = loadTask.getValue();
            if (result == null || result.isError() || result.data() == null) {
                paymentMethodLoadFailed = true;
                paymentMethodGroup.selectToggle(null);
                updatePaymentMethodView();
                updateGenerateInvoiceButtonState();
                showError("Unable to load payment methods", result == null
                        ? "Unable to load payment methods."
                        : Objects.toString(result.message(), "Unable to load payment methods."));
                return;
            }

            cashPaymentMethod = findPaymentMethod(result.data(), "cash");
            cardPaymentMethod = findPaymentMethod(result.data(), "card");
            cashMethodButton.setDisable(cashPaymentMethod == null);
            cardMethodButton.setDisable(cardPaymentMethod == null);

            if (cashPaymentMethod != null) {
                paymentMethodGroup.selectToggle(cashMethodButton);
            } else if (cardPaymentMethod != null) {
                paymentMethodGroup.selectToggle(cardMethodButton);
            } else {
                paymentMethodLoadFailed = true;
                showError("Payment methods are not configured", "Add Cash and Card payment methods before recording an invoice.");
            }
            updatePaymentMethodView();
            updateGenerateInvoiceButtonState();
        });

        loadTask.setOnFailed(event -> {
            isLoadingPaymentMethods = false;
            paymentMethodLoadFailed = true;
            paymentMethodGroup.selectToggle(null);
            updatePaymentMethodView();
            updateGenerateInvoiceButtonState();
            Throwable exception = loadTask.getException();
            log.error("Failed to load payment methods for invoice creation.", exception);
            showError("Unable to load payment methods", Objects.toString(
                    exception == null ? null : exception.getMessage(), "Unable to load payment methods."));
        });

        Thread thread = new Thread(loadTask, "Load Payment Methods Thread");
        thread.setDaemon(true);
        thread.start();
    }

    private PaymentMethod findPaymentMethod(List<PaymentMethod> paymentMethods, String name) {
        return paymentMethods.stream()
                .filter(method -> method.getMethod() != null && method.getMethod().toLowerCase(Locale.ROOT).contains(name))
                .findFirst()
                .orElse(null);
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
            serviceChargeField.clear();
            amountPaidField.clear();
            if (isLoadingInvoiceItems) {
                isInvoiceItemReloadPending = true;
            }
            updateInvoiceTotals();
            updateGenerateInvoiceButtonState();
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
        amountPaidField.clear();

        updateInvoiceTotals();
        loadInvoiceItems(repair);
    }

    // Loads the selected repair's invoice items asynchronously
    private void loadInvoiceItems(RepairRecord repair) {
        if (isLoadingInvoiceItems) {
            isInvoiceItemReloadPending = true;
            return;
        }

        if (repair.getId() == null) {
            updateGenerateInvoiceButtonState();
            return;
        }

        isLoadingInvoiceItems = true;
        updateGenerateInvoiceButtonState();
        startInvoiceItemLoad(repair);
    }

    private void startInvoiceItemLoad(RepairRecord repair) {
        Task<Result<List<SparePartAllocation>>> loadTask = new Task<>() {
            @Override
            protected Result<List<SparePartAllocation>> call() {
                return AppServices.getInstance().getSparePartAllocationService().findByRepairID(repair.getId());
            }
        };

        loadTask.setOnSucceeded(event -> {
            if (startPendingInvoiceItemLoad()) {
                return;
            }

            isLoadingInvoiceItems = false;
            Result<List<SparePartAllocation>> result = loadTask.getValue();
            if (result == null || result.isError() || result.data() == null) {
                allocationLoadFailed = true;
                updateGenerateInvoiceButtonState();
                showError("Unable to load invoice items", result == null
                        ? "Unable to load invoice items."
                        : Objects.toString(result.message(), "Unable to load invoice items."));
                return;
            }

            invoiceItems.setAll(result.data());
            updateInvoiceTotals();
            updateGenerateInvoiceButtonState();
        });

        loadTask.setOnFailed(event -> {
            Throwable exception = loadTask.getException();
            log.error("Failed to load invoice items.", exception);
            if (startPendingInvoiceItemLoad()) {
                return;
            }

            isLoadingInvoiceItems = false;
            allocationLoadFailed = true;
            updateGenerateInvoiceButtonState();
            showError("Unable to load invoice items", Objects.toString(
                    exception == null ? null : exception.getMessage(), "Unable to load invoice items."));
        });

        Thread thread = new Thread(loadTask, "Load Invoice Items Thread");
        thread.setDaemon(true);
        thread.start();
    }

    private boolean startPendingInvoiceItemLoad() {
        if (!isInvoiceItemReloadPending) {
            return false;
        }

        isInvoiceItemReloadPending = false;
        RepairRecord repair = repairDropdown.getValue();
        if (repair == null || repair.getId() == null) {
            isLoadingInvoiceItems = false;
            updateGenerateInvoiceButtonState();
            return true;
        }

        startInvoiceItemLoad(repair);
        return true;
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

        if (amountPaid.compareTo(BigDecimal.ZERO) <= 0) {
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
        invoice.setBalance(grandTotal.subtract(amountPaid).abs());
        invoice.setPaymentMethod(paymentMethod);

        Result<Invoice> result = AppServices.getInstance().getInvoiceService().add(invoice);
        if (result.isError() || result.data() == null) {
            showError(result.message(), result.description() == null ? result.message() : result.description());
            return;
        }

        boolean reportStarted = showInvoice(result.data());
        String invoiceNumber = formatInvoiceNumber(result.data().getId());
        repairDropdown.clearSelection();
        repairsRecords.remove(repair);
        updateRepairDetails(null);
        invoiceNumberLabel.setText(invoiceNumber);
        paymentInvoiceNumberLabel.setText("Invoice " + invoiceNumber);
        String reportDescription = reportStarted
                ? "The invoice report is opening."
                : "The invoice was saved, but its report could not be prepared.";
        showInformation("Invoice saved", "Invoice %s was saved and the repair was marked as collected. %s"
                .formatted(invoiceNumber, reportDescription));
    }

    // Helper methods
    private boolean showInvoice(Invoice invoice) {
        try {
            RepairRecord repair = invoice.getRepairRecord();
            Result<List<SparePartAllocation>> allocationsResult = sparePartAllocationService.findByRepairID(repair.getId());
            if (allocationsResult.isError() || allocationsResult.data() == null) {
                return false;
            }

            showInvoice(createReportParameters(invoice, repair), new JRBeanCollectionDataSource(allocationsResult.data()));
            return true;
        } catch (RuntimeException exception) {
            log.error("Failed to prepare invoice report.", exception);
            return false;
        }
    }

    private void showInvoice(Map<String, Object> parameters, JRBeanCollectionDataSource dataSource) {
        Objects.requireNonNull(parameters, "parameters must not be null");
        Objects.requireNonNull(dataSource, "dataSource must not be null");

        Task<JasperPrint> reportTask = new Task<>() {
            @Override
            protected JasperPrint call() throws Exception {
                try (InputStream reportStream = InvoicesPaymentsController.class.getResourceAsStream(INVOICE_REPORT_RESOURCE)) {
                    if (reportStream == null) {
                        throw new IllegalStateException("Invoice report resource was not found: " + INVOICE_REPORT_RESOURCE);
                    }
                    return JasperFillManager.fillReport(reportStream, parameters, dataSource);
                }
            }
        };

        reportTask.setOnSucceeded(event -> {
            JasperPrint jasperPrint = reportTask.getValue();
            SwingUtilities.invokeLater(() -> JasperViewer.viewReport(jasperPrint, false));
        });
        reportTask.setOnFailed(event -> {
            Throwable exception = reportTask.getException();
            if (exception != null) {
                log.error("Invoice report generation failed.", exception);
            }
            AlertDialog alertDialog = new AlertDialog(null)
                    .setIcon(FontIcon.of(Feather.INFO))
                    .setTitle("Invoice report")
                    .setDescription(exception == null || exception.getMessage() == null
                            ? "The invoice report could not be generated."
                            : exception.getMessage())
                    .setCancelText("Cancel")
                    .setConfirmText("OK");
            alertDialog.showAndWait();
        });

        Thread thread = new Thread(reportTask, "invoice-report");
        thread.setDaemon(true);
        thread.start();
    }

    private Map<String, Object> createReportParameters(Invoice invoice, RepairRecord repair) {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("invoiceId", IdFormatter.formatInvoice(invoice.getId()));
        parameters.put("invoiceDate", invoice.getInvoiceDate() == null ? "" : invoice.getInvoiceDate()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        parameters.put("customerName", repair.getCustomer() == null ? "" : valueOrEmpty(repair.getCustomer().getName()));
        parameters.put("email", repair.getCustomer() == null ? "" : valueOrEmpty(repair.getCustomer().getEmail()));
        parameters.put("mobile", repair.getCustomer() == null ? "" : valueOrEmpty(repair.getCustomer().getPhone()));
        parameters.put("address", repair.getCustomer() == null ? "" : valueOrEmpty(repair.getCustomer().getAddress()));
        parameters.put("deviceName", getDeviceName(repair));
        parameters.put("fault", valueOrEmpty(repair.getReportedFault()));
        parameters.put("subtotal", formatAmount(invoice.getPartsTotal()));
        parameters.put("serviceCharge", formatAmount(invoice.getServiceCharge()));
        parameters.put("total", formatAmount(invoice.getGrandTotal()));
        parameters.put("balance", formatAmount(invoice.getBalance()));
        parameters.put("paid", formatAmount(invoice.getAmountPaid()));
        PaymentMethod paymentMethod = invoice.getPaymentMethod();
        parameters.put("paymentMethod", paymentMethod == null ? "" : valueOrEmpty(paymentMethod.getMethod()));
        return parameters;
    }

    private String formatAmount(BigDecimal amount) {
        return amount == null ? "0.00" : amount.toPlainString();
    }

    private String getDeviceName(RepairRecord repair) {
        String deviceType = repair.getDeviceType() == null ? "" : valueOrEmpty(repair.getDeviceType().getType());
        return List.of(deviceType, valueOrEmpty(repair.getBrand()), valueOrEmpty(repair.getModel())).stream()
                .filter(value -> !value.isBlank())
                .collect(java.util.stream.Collectors.joining(" "));
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }

    private void setInitialValues() {
        invoiceNumberLabel.setText("DRAFT");
        paymentInvoiceNumberLabel.setText("Invoice DRAFT");
        updateInvoiceTotals();
    }

    private void updateGenerateInvoiceButtonState() {
        generateInvoiceButton.setDisable(isLoadingRepairRecords || isLoadingPaymentMethods || isLoadingInvoiceItems
                || repairLoadFailed || paymentMethodLoadFailed || (cashPaymentMethod == null && cardPaymentMethod == null));
    }

    private String textOrDash(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }

    private BigDecimal amountOrZero(BigDecimal amount) {
        return amount == null ? ZERO : amount;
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

    // Error and information dialogs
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