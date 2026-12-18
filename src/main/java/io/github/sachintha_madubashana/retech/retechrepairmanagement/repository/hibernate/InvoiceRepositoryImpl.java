package io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.hibernate;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.HibernateSessionFactory;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.*;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Invoice;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.PaymentMethod;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairRecord;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairStatusCode;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.User;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.InvoiceRepository;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public class InvoiceRepositoryImpl implements InvoiceRepository {
    private final ModelMapper modelMapper = new ModelMapper();

    @Override
    public Optional<Invoice> findByRepairId(int repairId) {
        if (repairId <= 0) return Optional.empty();

        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            InvoiceEntity invoiceEntity = session.createQuery(
                            "SELECT i FROM InvoiceEntity i " +
                                    "JOIN FETCH i.repairRecord r " +
                                    "LEFT JOIN FETCH r.customer " +
                                    "LEFT JOIN FETCH r.createdBy " +
                                    "LEFT JOIN FETCH r.deviceType " +
                                    "LEFT JOIN FETCH r.technician " +
                                    "LEFT JOIN FETCH r.repairStatus " +
                                    "LEFT JOIN FETCH i.processedBy " +
                                    "LEFT JOIN FETCH i.paymentMethod " +
                                    "WHERE r.id = :repairId",
                            InvoiceEntity.class)
                    .setParameter("repairId", repairId)
                    .uniqueResult();
            return Optional.ofNullable(invoiceEntity).map(this::toModel);
        }
    }

    @Override
    public BigDecimal sumPaidAmountBetween(LocalDateTime from, LocalDateTime to) {
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            BigDecimal paidAmount = session.createQuery(
                            "SELECT SUM(i.grandTotal) FROM InvoiceEntity i WHERE i.invoiceDate >= :from AND i.invoiceDate < :to",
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
                        || !RepairStatusCode.READY_FOR_COLLECTION.displayName().equalsIgnoreCase(repairRecord.getRepairStatus().getStatus())) {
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
                        .setParameter("status", RepairStatusCode.COLLECTED.displayName().toLowerCase(Locale.ROOT))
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
            throw new RuntimeException("Failed to count invoices between the specified dates.", e);
        }
    }

    private Invoice toModel(InvoiceEntity invoiceEntity) {
        Invoice invoice = new Invoice();
        invoice.setId(invoiceEntity.getId());
        RepairRecord repairRecord = modelMapper.map(invoiceEntity.getRepairRecord(), RepairRecord.class);
        UserEntity createdBy = invoiceEntity.getRepairRecord().getCreatedBy();
        repairRecord.setCreatedBy(createdBy == null ? null : new User(createdBy.getUsername(), null));
        invoice.setRepairRecord(repairRecord);
        invoice.setProcessedBy(invoiceEntity.getProcessedBy() == null
                ? null
                : new User(invoiceEntity.getProcessedBy().getUsername(), null));
        invoice.setPartsTotal(invoiceEntity.getPartsTotal());
        invoice.setServiceCharge(invoiceEntity.getServiceCharge());
        invoice.setGrandTotal(invoiceEntity.getGrandTotal());
        invoice.setAmountPaid(invoiceEntity.getPaidAmount());
        invoice.setBalance(invoiceEntity.getBalance());
        PaymentMethodEntity paymentMethodEntity = invoiceEntity.getPaymentMethod();
        invoice.setPaymentMethod(paymentMethodEntity == null
                ? null
                : new PaymentMethod(paymentMethodEntity.getId(), paymentMethodEntity.getMethod()));
        invoice.setInvoiceDate(invoiceEntity.getInvoiceDate());
        return invoice;
    }

    // Validates and resolves invoice references before populating the entity.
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