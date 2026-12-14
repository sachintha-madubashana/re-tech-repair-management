package io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.hibernate;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.HibernateSessionFactory;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.InvoiceEntity;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.PaymentMethodEntity;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.RepairRecordEntity;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.RepairStatusEntity;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.UserEntity;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Invoice;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.InvoiceRepository;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Objects;

public class InvoiceRepositoryImpl implements InvoiceRepository {
    @Override
    public BigDecimal sumPaidAmountBetween(LocalDateTime from, LocalDateTime to) {
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            BigDecimal paidAmount = session.createQuery(
                            "SELECT SUM(i.paidAmount) FROM InvoiceEntity i WHERE i.invoiceDate >= :from AND i.invoiceDate < :to",
                            BigDecimal.class)
                    .setParameter("from", from)
                    .setParameter("to", to)
                    .uniqueResult();
            return paidAmount == null ? BigDecimal.ZERO : paidAmount;
        }
    }

    @Override
    public boolean add(Invoice invoice) {
        Objects.requireNonNull(invoice, "invoice must not be null");
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                InvoiceEntity invoiceEntity = new InvoiceEntity();
                mapToEntity(session, invoice, invoiceEntity);
                RepairRecordEntity repairRecord = session.find(RepairRecordEntity.class, invoice.getRepairRecord().getId());
                if (repairRecord == null || repairRecord.getRepairStatus() == null
                        || !"Ready for Collection".equalsIgnoreCase(repairRecord.getRepairStatus().getStatus())) {
                    throw new IllegalArgumentException("Only repairs ready for collection can be invoiced.");
                }

                Long existingInvoices = session.createQuery(
                                "SELECT COUNT(i.id) FROM InvoiceEntity i WHERE i.repairRecord.id = :repairId", Long.class)
                        .setParameter("repairId", repairRecord.getId())
                        .getSingleResult();
                if (existingInvoices > 0) {
                    throw new IllegalArgumentException("An invoice already exists for this repair.");
                }

                RepairStatusEntity collectedStatus = session.createQuery(
                                "FROM RepairStatusEntity s WHERE lower(s.status) = :status", RepairStatusEntity.class)
                        .setParameter("status", "collected")
                        .uniqueResult();
                if (collectedStatus == null) {
                    throw new IllegalStateException("The Collected repair status is not configured.");
                }

                invoiceEntity.setInvoiceDate(LocalDateTime.now(ZoneId.systemDefault()));
                session.persist(invoiceEntity);
                repairRecord.setRepairStatus(collectedStatus);
                transaction.commit();
                invoice.setId(invoiceEntity.getId());
                invoice.setInvoiceDate(invoiceEntity.getInvoiceDate());
                return true;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) transaction.rollback();
                exception.printStackTrace();
                throw new RuntimeException("Failed to add invoice.", exception);
            }
        }
    }

    @Override
    public Long countBetween(LocalDate from, LocalDate to) {
        Objects.requireNonNull(from, "from must not be null");
        Objects.requireNonNull(to, "to must not be null");
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            return session.createQuery("SELECT COUNT(i.id) FROM InvoiceEntity i WHERE i.invoiceDate >= :from AND i.invoiceDate < :to",
                            Long.class)
                    .setParameter("from", from.atStartOfDay())
                    .setParameter("to", to.atStartOfDay())
                    .uniqueResult();
        } catch (RuntimeException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to count invoices between the specified dates.", e);
        }
    }
    private void mapToEntity(Session session, Invoice invoice, InvoiceEntity invoiceEntity) {
        if (invoice.getRepairRecord() == null || invoice.getRepairRecord().getId() == null
                || invoice.getRepairRecord().getId() <= 0) {
            throw new IllegalArgumentException("A valid repair record is required.");
        }
        if (invoice.getProcessedBy() == null || invoice.getProcessedBy().username() == null
                || invoice.getProcessedBy().username().isBlank()) {
            throw new IllegalArgumentException("A valid processing user is required.");
        }
        if (invoice.getPaymentMethod() == null || invoice.getPaymentMethod().getId() == null
                || invoice.getPaymentMethod().getId() <= 0) {
            throw new IllegalArgumentException("A valid payment method is required.");
        }

        RepairRecordEntity repairRecord = session.find(RepairRecordEntity.class, invoice.getRepairRecord().getId());
        if (repairRecord == null) throw new IllegalArgumentException("The repair record does not exist.");

        UserEntity processedBy = session.createQuery(
                        "FROM UserEntity WHERE username = :username", UserEntity.class)
                .setParameter("username", invoice.getProcessedBy().username())
                .uniqueResult();
        if (processedBy == null) throw new IllegalArgumentException("The processing user does not exist.");

        PaymentMethodEntity paymentMethod = session.find(PaymentMethodEntity.class, invoice.getPaymentMethod().getId());
        if (paymentMethod == null) throw new IllegalArgumentException("The payment method does not exist.");

        invoiceEntity.setRepairRecord(repairRecord);
        invoiceEntity.setProcessedBy(processedBy);
        invoiceEntity.setPartsTotal(invoice.getPartsTotal());
        invoiceEntity.setServiceCharge(invoice.getServiceCharge());
        invoiceEntity.setGrandTotal(invoice.getGrandTotal());
        invoiceEntity.setPaidAmount(invoice.getAmountPaid());
        invoiceEntity.setBalance(invoice.getBalance());
        invoiceEntity.setPaymentMethod(paymentMethod);
    }
}