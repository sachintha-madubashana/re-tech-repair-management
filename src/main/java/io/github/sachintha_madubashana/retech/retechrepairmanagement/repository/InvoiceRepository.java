package io.github.sachintha_madubashana.retech.retechrepairmanagement.repository;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Invoice;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

public interface InvoiceRepository {
    boolean add(Invoice invoice);
    Optional<Invoice> findByRepairId(int repairId);
    BigDecimal sumPaidAmountBetween(LocalDateTime from, LocalDateTime to);
    Long countBetween(LocalDate from, LocalDate to);
}