package io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.hibernate;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.HibernateSessionFactory;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.RepairRecordEntity;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.SparePartAllocationEntity;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.SparePartEntity;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.SparePartAllocation;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.SparePartAllocationRepository;
import jakarta.persistence.LockModeType;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.modelmapper.ModelMapper;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;

public class SparePartAllocationRepositoryImpl implements SparePartAllocationRepository {
    private final ModelMapper modelMapper = new ModelMapper();

    @Override
    public boolean add(SparePartAllocation allocation) {
        Objects.requireNonNull(allocation, "allocation must not be null");
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                SparePartAllocationEntity allocationEntity = new SparePartAllocationEntity();
                mapToEntity(session, allocation, allocationEntity);
                allocationEntity.setAllocatedDate(LocalDateTime.now(ZoneId.systemDefault()));
                session.persist(allocationEntity);
                transaction.commit();
                allocation.setId(allocationEntity.getId());
                allocation.setAllocatedDate(allocationEntity.getAllocatedDate());
                return true;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) transaction.rollback();
                throw new RuntimeException("Failed to add spare part allocation.", exception);
            }
        }
    }

    @Override
    public boolean update(SparePartAllocation allocation) {
        Objects.requireNonNull(allocation, "allocation must not be null");
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                SparePartAllocationEntity allocationEntity = session.find(SparePartAllocationEntity.class, allocation.getId(), LockModeType.PESSIMISTIC_WRITE);
                if (allocationEntity == null) {
                    transaction.rollback();
                    return false;
                }

                SparePartEntity previousSparePart = session.find(SparePartEntity.class, allocationEntity.getSparePart().getId(), LockModeType.PESSIMISTIC_WRITE);
                int previousQuantity = allocationEntity.getQuantity();
                mapToEntity(session, allocation, allocationEntity);
                SparePartEntity updatedSparePart = allocationEntity.getSparePart();
                if (previousSparePart.getId().equals(updatedSparePart.getId())) {
                    adjustStock(updatedSparePart, allocation.getQuantity() - previousQuantity);
                } else {
                    adjustStock(previousSparePart, -previousQuantity);
                    adjustStock(updatedSparePart, allocation.getQuantity());
                }
                transaction.commit();
                return true;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) transaction.rollback();
                throw new RuntimeException("Failed to update spare part allocation.", exception);
            }
        }
    }

    @Override
    public boolean delete(int id) {
        if (id <= 0) return false;

        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                SparePartAllocationEntity allocationEntity = session.find(SparePartAllocationEntity.class, id, LockModeType.PESSIMISTIC_WRITE);
                if (allocationEntity == null) {
                    transaction.rollback();
                    return false;
                }

                SparePartEntity sparePart = session.find(SparePartEntity.class, allocationEntity.getSparePart().getId(), LockModeType.PESSIMISTIC_WRITE);
                adjustStock(sparePart, -allocationEntity.getQuantity());
                session.remove(allocationEntity);
                transaction.commit();
                return true;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) transaction.rollback();
                throw new RuntimeException("Failed to delete spare part allocation.", exception);
            }
        }
    }

    @Override
    public List<SparePartAllocation> findByRepairID(int repairID) {
        if (repairID <= 0) return List.of();

        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            return session.createQuery(
                            "FROM SparePartAllocationEntity a " +
                                    "JOIN FETCH a.repairRecord r " +
                                    "JOIN FETCH r.customer " +
                                    "JOIN FETCH r.createdBy " +
                                    "JOIN FETCH r.deviceType " +
                                    "JOIN FETCH r.technician " +
                                    "JOIN FETCH r.repairStatus " +
                                    "JOIN FETCH a.sparePart s " +
                                    "JOIN FETCH s.category " +
                                    "WHERE r.id = :repairID ORDER BY a.id ASC",
                            SparePartAllocationEntity.class)
                    .setParameter("repairID", repairID)
                    .getResultList()
                    .stream()
                    .map(this::toDto)
                    .toList();
        }
    }

    @Override
    public long countByRepairID(int repairID) {
        if (repairID <= 0) return 0;

        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            return session.createQuery("SELECT COUNT(a.id) FROM SparePartAllocationEntity a WHERE a.repairRecord.id = :repairID", Long.class)
                    .setParameter("repairID", repairID)
                    .getSingleResult();
        }
    }

    // Converts an allocation entity to the model representation.
    private SparePartAllocation toDto(SparePartAllocationEntity allocationEntity) {
        return modelMapper.map(allocationEntity, SparePartAllocation.class);
    }

    // Validates and resolves allocation references before populating the entity.
    private void mapToEntity(Session session, SparePartAllocation allocation, SparePartAllocationEntity allocationEntity) {
        if (allocation.getRepairRecord() == null || allocation.getRepairRecord().getId() == null
                || allocation.getRepairRecord().getId() <= 0) {
            throw new IllegalArgumentException("A valid repair record is required.");
        }
        if (allocation.getSparePart() == null || allocation.getSparePart().getId() == null
                || allocation.getSparePart().getId() <= 0) {
            throw new IllegalArgumentException("A valid spare part is required.");
        }

        RepairRecordEntity repairRecord = session.find(RepairRecordEntity.class, allocation.getRepairRecord().getId());
        if (repairRecord == null) throw new IllegalArgumentException("The repair record does not exist.");

        SparePartEntity sparePart = session.find(SparePartEntity.class, allocation.getSparePart().getId(), LockModeType.PESSIMISTIC_WRITE);
        if (sparePart == null) throw new IllegalArgumentException("The spare part does not exist.");

        if (allocationEntity.getId() == null) {
            adjustStock(sparePart, allocation.getQuantity());
        }
        allocationEntity.setRepairRecord(repairRecord);
        allocationEntity.setSparePart(sparePart);
        allocationEntity.setQuantity(allocation.getQuantity());
        allocationEntity.setRecordedUnitPrice(allocation.getRecordedUnitPrice());
        allocationEntity.setLineTotalPrice(allocation.getLineTotalPrice());
    }

    // Applies a stock adjustment while preventing invalid quantities.
    private void adjustStock(SparePartEntity sparePart, int quantityConsumed) {
        Integer stockQuantity = sparePart.getStockQuantity();
        if (stockQuantity == null || (quantityConsumed > 0 && stockQuantity < quantityConsumed)) {
            throw new IllegalArgumentException("The spare part does not have enough stock.");
        }

        long updatedStock = (long) stockQuantity - quantityConsumed;
        if (updatedStock < 0 || updatedStock > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("The spare part stock quantity is invalid.");
        }
        sparePart.setStockQuantity((int) updatedStock);
    }
}