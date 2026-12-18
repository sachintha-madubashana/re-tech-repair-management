package io.github.sachintha_madubashana.retech.retechrepairmanagement.service;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Invoice;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.PaymentMethod;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairRecord;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.SparePartAllocation;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.InvoiceRepository;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.IdFormatter;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertDialog;
import javafx.application.Platform;
import javafx.concurrent.Task;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
public class InvoiceService {
    private static final String INVOICE_REPORT_RESOURCE = "/io/github/sachintha_madubashana/retech/retechrepairmanagement/report/re_tech_invoice.jasper";

    private final InvoiceRepository invoiceRepository;
    private final SparePartAllocationService sparePartAllocationService;

    public InvoiceService(InvoiceRepository invoiceRepository, SparePartAllocationService sparePartAllocationService) {
        this.invoiceRepository = invoiceRepository;
        this.sparePartAllocationService = sparePartAllocationService;
    }

    // Service methods
    public Result<Invoice> add(Invoice invoice) {
        String validationError = validate(invoice);
        if (validationError != null) {
            return Result.error("Invalid invoice", validationError);
        }

        try {
            if (!invoiceRepository.add(invoice)) {
                return Result.error("Unable to add invoice", "The invoice could not be saved.");
            }
        } catch (RuntimeException exception) {
            log.error("Failed to add invoice.", exception);
            return Result.error("Unable to add invoice", "The invoice could not be saved.");
        }

        boolean reportStarted = showInvoice(invoice);
        String description = reportStarted
                ? "The invoice has been added and its report is opening."
                : "The invoice has been added, but its report could not be prepared.";
        return Result.success("Invoice added successfully", description, invoice);
    }

    public Result<BigDecimal> getPaidAmountBetween(LocalDateTime from, LocalDateTime to) {
        if (from == null || to == null || !from.isBefore(to)) {
            return Result.error("Invalid invoice date range", "A valid start and end date are required.");
        }

        try {
            return Result.success("Invoice revenue retrieved successfully", invoiceRepository.sumPaidAmountBetween(from, to));
        } catch (RuntimeException exception) {
            log.error("Failed to retrieve invoice revenue.", exception);
            return Result.error("Unable to retrieve invoice revenue", "Invoice revenue could not be retrieved.");
        }
    }

    // Util methods
    private boolean showInvoice(Invoice invoice) {
        try {
            RepairRecord repair = invoice.getRepairRecord();
            Result<List<SparePartAllocation>> allocationsResult = sparePartAllocationService.findByRepairID(repair.getId());
            if (allocationsResult.isError() || allocationsResult.data() == null) {
                return false;
            }

            showInvoice(
                    createReportParameters(invoice, repair),
                    new JRBeanCollectionDataSource(allocationsResult.data())
            );
            return true;
        } catch (RuntimeException exception) {
            log.error("Failed to prepare invoice report.", exception);
            return false;
        }
    }

    public void showInvoice(Map<String, Object> parameters, JRBeanCollectionDataSource dataSource) {
        Objects.requireNonNull(parameters, "parameters must not be null");
        Objects.requireNonNull(dataSource, "dataSource must not be null");

        Task<JasperPrint> reportTask = new Task<>() {
            @Override
            protected JasperPrint call() throws Exception {
                try (InputStream reportStream = ReportService.class.getResourceAsStream(INVOICE_REPORT_RESOURCE)) {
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

            Platform.runLater(() -> {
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

    private String validate(Invoice invoice) {
        if (invoice == null) {
            return "Invoice information is required.";
        }
        if (invoice.getRepairRecord() == null || invoice.getRepairRecord().getId() == null
                || invoice.getRepairRecord().getId() <= 0) {
            return "A valid repair record is required.";
        }
        if (invoice.getProcessedBy() == null || invoice.getProcessedBy().username() == null
                || invoice.getProcessedBy().username().isBlank()) {
            return "A valid processing user is required.";
        }
        if (invoice.getPaymentMethod() == null || invoice.getPaymentMethod().getId() == null
                || invoice.getPaymentMethod().getId() <= 0) {
            return "A valid payment method is required.";
        }
        String amountError = validateAmounts(invoice);
        if (amountError != null) {
            return amountError;
        }
        if (invoice.getPartsTotal().add(invoice.getServiceCharge()).compareTo(invoice.getGrandTotal()) != 0) {
            return "Grand total must equal the parts total plus the service charge.";
        }
        return null;
    }

    private String validateAmounts(Invoice invoice) {
        if (!isValidAmount(invoice.getPartsTotal())) {
            return "Parts total must be non-negative and fit within 10 digits and 2 decimal places.";
        }
        if (!isValidAmount(invoice.getServiceCharge())) {
            return "Service charge must be non-negative and fit within 10 digits and 2 decimal places.";
        }
        if (!isValidAmount(invoice.getGrandTotal())) {
            return "Grand total must be non-negative and fit within 10 digits and 2 decimal places.";
        }
        if (!isValidAmount(invoice.getAmountPaid())) {
            return "Amount paid must be non-negative and fit within 10 digits and 2 decimal places.";
        }
        return null;
    }

    private boolean isValidAmount(BigDecimal amount) {
        return amount != null && amount.signum() >= 0 && amount.scale() <= 2
                && amount.precision() - amount.scale() <= 8;
    }
}