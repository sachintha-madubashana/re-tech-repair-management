package io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.hibernate;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.HibernateSessionFactory;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.CustomerEntity;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.DeviceTypeEntity;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.RepairRecordEntity;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.RepairStatusEntity;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.TechnicianEntity;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.UserEntity;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairRecord;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairStatus;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.RepairRepository;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.SearchTermUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import org.modelmapper.ModelMapper;

import java.time.LocalDate;
import java.util.*;

public class RepairRepositoryImpl implements RepairRepository {
    private final ModelMapper modelMapper = new ModelMapper();

    public RepairRepositoryImpl() {
        modelMapper.typeMap(RepairRecord.class, RepairRecordEntity.class);
    }

    @Override
    public Optional<RepairRecord> findById(int id) {
        if (id <= 0) return Optional.empty();

        try(Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            RepairRecordEntity repairRecordEntity = session.find(RepairRecordEntity.class, id);
            if (repairRecordEntity != null) return Optional.of(toDto(repairRecordEntity));
        }

        return Optional.empty();
    }

    @Override
    public boolean existsById(int id) {
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            return session.find(RepairRecordEntity.class, id) != null;
        }
    }

    @Override
    public List<RepairRecord> find(List<String> terms, List<RepairStatus> statuses, LocalDate from, LocalDate to, int page, int pageSize) {
        if (page < 0) return List.of();
        if (pageSize <= 0) {
            throw new IllegalArgumentException("pageSize must be greater than zero");
        }

        StringBuilder queryString = new StringBuilder("FROM RepairRecordEntity r WHERE 1=1");

        List<String> searchTerms = SearchTermUtil.normalizeForLike(terms);
        Map<String, Object> params = appendWhereClause(queryString, searchTerms, statuses, from, to);

        queryString.append(" ORDER BY r.receivedDate ASC");

        try(Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            Query<RepairRecordEntity> query = session.createQuery(queryString.toString(), RepairRecordEntity.class);
            params.forEach(query::setParameter);

            return query.setFirstResult(Math.multiplyExact(page, pageSize))
                    .setMaxResults(pageSize)
                    .getResultList()
                    .stream()
                    .map(this::toDto)
                    .toList();
        }


    }

    @Override
    public long count(List<String> terms, List<RepairStatus> statuses, LocalDate from, LocalDate to) {
        StringBuilder queryString = new StringBuilder("SELECT COUNT(r.id) FROM RepairRecordEntity r WHERE 1=1");
        List<String> searchTerms = SearchTermUtil.normalizeForLike(terms);
        Map<String, Object> params = appendWhereClause(queryString, searchTerms, statuses, from, to);

        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            Query<Long> query = session.createQuery(queryString.toString(), Long.class);
            params.forEach(query::setParameter);
            return query.getSingleResult();
        }
    }

    @Override
    public boolean save(RepairRecord repairRecord) {
        Objects.requireNonNull(repairRecord, "Repair Recode must not be null");
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                RepairRecordEntity repairRecordEntity = toEntity(session, repairRecord);
                session.persist(repairRecordEntity);

                transaction.commit();
                repairRecord.setId(repairRecordEntity.getId());
                return true;
            } catch (RuntimeException e) {
                if (transaction != null && transaction.isActive()) transaction.rollback();
                throw new RuntimeException("Failed to save repair record.", e);
            }
        }
    }

    @Override
    public boolean update(RepairRecord repairRecord) {
        Objects.requireNonNull(repairRecord, "Repair Recode must not be null");
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                RepairRecordEntity repairRecordEntity = session.find(RepairRecordEntity.class, repairRecord.getId());
                if (repairRecordEntity == null) {
                    throw new IllegalArgumentException("Repair record does not exist: " + repairRecord.getId());
                }

                String statusName = repairRecord.getRepairStatus().getStatus().trim();
                RepairStatusEntity repairStatusEntity = session.createQuery(
                                "FROM RepairStatusEntity WHERE status = :status", RepairStatusEntity.class)
                        .setParameter("status", statusName)
                        .uniqueResult();
                if (repairStatusEntity == null) {
                    throw new IllegalArgumentException("Repair status does not exist: " + statusName);
                }

                repairRecordEntity.setDiagnosis(repairRecord.getDiagnosis());
                repairRecordEntity.setTechnicianNotes(repairRecord.getTechnicianNotes());
                repairRecordEntity.setFinalServiceCharge(repairRecord.getFinalServiceCharge());
                repairRecordEntity.setRepairStatus(repairStatusEntity);
                repairRecord.getRepairStatus().setId(repairStatusEntity.getId());
                transaction.commit();
                return true;
            } catch (RuntimeException e) {
                if (transaction != null && transaction.isActive()) transaction.rollback();
                throw new RuntimeException("Failed to update repair record.", e);
            }
        }
    }

    @Override
    public boolean deleteById(int id) {
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                RepairRecordEntity repairRecordEntity = session.find(RepairRecordEntity.class, id);

                if (repairRecordEntity == null) return false;

                session.remove(repairRecordEntity);
                transaction.commit();
                return true;
            } catch (RuntimeException e) {
                if (transaction != null && transaction.isActive()) transaction.rollback();
                throw new RuntimeException("Failed to delete repair record.", e);
            }
        }
    }

    @Override
    public int getNextId() {
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            int lastId = session.createQuery("SELECT COALESCE(MAX(r.id), 0) FROM RepairRecordEntity r", Integer.class).getSingleResult();
            return Math.addExact(lastId, 1);
        }
    }

    @Override
    public Map<RepairStatus, Long> countByStatus(List<RepairStatus> statuses, LocalDate from, LocalDate to) {
        StringBuilder queryString = new StringBuilder("SELECT r.repairStatus.status, COUNT(r.id) FROM RepairRecordEntity r WHERE 1=1");
        Map<String, Object> params = appendWhereClause(queryString, List.of(), statuses, from, to);
        queryString.append(" GROUP BY r.repairStatus.status");

        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            Query<Object[]> query = session.createQuery(queryString.toString(), Object[].class);
            params.forEach(query::setParameter);

            List<Object[]> results = query.getResultList();
            Map<RepairStatus, Long> statusCounts = new HashMap<>();
            for (Object[] result : results) {
                String statusName = (String) result[0];
                Long count = (Long) result[1];
                statusCounts.put(new RepairStatus(statusName), count);
            }
            return statusCounts;
        } catch (RuntimeException e) {
            throw new RuntimeException("Failed to count repair records by status.", e);
        }
    }

    // Helper method to append WHERE clause for search terms, statuses, and date range
    private Map<String, Object> appendWhereClause(StringBuilder queryString, List<String> terms, List<RepairStatus> statuses, LocalDate from, LocalDate to) {
        Map<String, Object> params = new HashMap<>();

        for (int i = 0; i < terms.size(); i++) {
            if (terms.get(i) == null || terms.get(i).isBlank()) continue;
            String paramKey = "term" + i;
            queryString
                    .append(" AND (lower(cast(r.id as String)) LIKE :").append(paramKey)
                    .append(" OR lower(r.brand) LIKE :").append(paramKey)
                    .append(" OR lower(r.model) LIKE :").append(paramKey)
                    .append(" OR lower(r.serialNumber) LIKE :").append(paramKey)
                    .append(" OR lower(r.customer.name) LIKE :").append(paramKey)
                    .append(')');
            params.put(paramKey, terms.get(i));
        }
        if (statuses != null && !statuses.isEmpty()) {
            queryString.append(" AND r.repairStatus.status IN (");
            for(int i = 0; i < statuses.size(); i++) {
                String paramName = "status" + i;
                queryString.append(":").append(paramName);
                if(i < statuses.size() - 1) {
                    queryString.append(", ");
                }
                params.put(paramName, statuses.get(i).getStatus());
            }
            queryString.append(")");
        }
        if(from != null && to != null) {
            queryString.append(" AND r.receivedDate BETWEEN :from AND :to");
            params.put("from", from);
            params.put("to", to);
        } else if (from != null) {
            queryString.append(" AND r.receivedDate >= :from");
            params.put("from", from);
        } else if (to != null) {
            queryString.append(" AND r.receivedDate <= :to");
            params.put("to", to);
        }

        return params;
    }

    // Helper methods to convert between RepairRecord and RepairRecordEntity
    private RepairRecord toDto(RepairRecordEntity repairRecordEntity) {
        return modelMapper.map(repairRecordEntity, RepairRecord.class);
    }

    private RepairRecordEntity toEntity(Session session, RepairRecord repairRecord) {
        RepairRecordEntity repairRecordEntity = modelMapper.map(repairRecord, RepairRecordEntity.class);
        UserEntity createdBy = session.createQuery(
                        "FROM UserEntity WHERE username = :username", UserEntity.class)
                .setParameter("username", repairRecord.getCreatedBy().username())
                .uniqueResult();
        if (createdBy == null) {
            throw new IllegalArgumentException("The registering user does not exist.");
        }

        repairRecordEntity.setCustomer(session.getReference(CustomerEntity.class, repairRecord.getCustomer().getId()));
        repairRecordEntity.setCreatedBy(createdBy);
        repairRecordEntity.setDeviceType(session.getReference(DeviceTypeEntity.class, repairRecord.getDeviceType().getId()));
        repairRecordEntity.setTechnician(session.getReference(TechnicianEntity.class, repairRecord.getTechnician().getId()));
        String statusName = repairRecord.getRepairStatus().getStatus().trim();
        RepairStatusEntity repairStatusEntity = session.createQuery(
                        "FROM RepairStatusEntity WHERE status = :status", RepairStatusEntity.class)
                .setParameter("status", statusName)
                .uniqueResult();
        if (repairStatusEntity == null) {
            throw new IllegalArgumentException("Repair status does not exist: " + statusName);
        }

        repairRecordEntity.setRepairStatus(repairStatusEntity);
        repairRecord.getRepairStatus().setId(repairStatusEntity.getId());
        return repairRecordEntity;
    }
}
