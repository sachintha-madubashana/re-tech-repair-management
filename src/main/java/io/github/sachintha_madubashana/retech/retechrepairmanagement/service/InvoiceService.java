package io.github.sachintha_madubashana.retech.retechrepairmanagement.service;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Invoice;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.PaymentMethod;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.InvoiceRepository;

import java.math.BigDecimal;

public class InvoiceService {
    private final InvoiceRepository invoiceRepository;

    public InvoiceService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    public Result<Invoice> add(Invoice invoice) {
        String validationError = validate(invoice);
        if (validationError != null) {
            return Result.error("Invalid invoice", validationError);
        }

        try {
            if (!invoiceRepository.add(invoice)) {
                return Result.error("Unable to add invoice", "The invoice could not be saved.");
            }
        } catch (RuntimeException e) {
            e.printStackTrace();
            return Result.error("Unable to add invoice", "The invoice could not be saved.");

        }

        return Result.success("Invoice added successfully", "The invoice has been added.", invoice);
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
//        if (!isValidAmount(invoice.getBalance())) {
//            return "Balance must be non-negative and fit within 10 digits and 2 decimal places.";
//        }
        if (invoice.getPartsTotal().add(invoice.getServiceCharge()).compareTo(invoice.getGrandTotal()) != 0) {
            return "Grand total must equal the parts total plus the service charge.";
        }
        if (invoice.getBalance().compareTo(invoice.getGrandTotal().subtract(invoice.getAmountPaid())) != 0) {
            return "Balance must equal the grand total minus the amount paid.";
        }
        return null;
    }

    private boolean isValidAmount(BigDecimal amount) {
        return amount != null && amount.signum() >= 0 && amount.scale() <= 2
                && amount.precision() - amount.scale() <= 8;
    }
}