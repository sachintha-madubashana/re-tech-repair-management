package io.github.sachintha_madubashana.retech.retechrepairmanagement.service;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Invoice;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.InvoiceRepository;
import lombok.extern.slf4j.Slf4j;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
public class InvoiceService {
    private final InvoiceRepository invoiceRepository;

    public InvoiceService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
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

        return Result.success("Invoice added successfully", "The invoice has been added.", invoice);
    }

    public Result<Invoice> findByRepairId(int repairId) {
        if (repairId <= 0) {
            return Result.error("Invalid repair ID", "A valid repair ID is required.");
        }

        try {
            Optional<Invoice> invoice = invoiceRepository.findByRepairId(repairId);
            return Result.success("Invoice retrieved successfully", invoice.orElse(null));
        } catch (RuntimeException exception) {
            log.error("Failed to retrieve invoice for repair {}.", repairId, exception);
            return Result.error("Unable to retrieve invoice", "The invoice for this repair could not be retrieved.");
        }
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