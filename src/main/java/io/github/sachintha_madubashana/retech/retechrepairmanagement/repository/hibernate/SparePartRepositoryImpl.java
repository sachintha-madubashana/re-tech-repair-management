package io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.hibernate;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.HibernateSessionFactory;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.SparePartCategoryEntity;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.SparePartEntity;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.SparePartCategory;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.SpareParts;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.SparePartRepository;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.IdFormatter;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.SearchTermUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.*;

public class SparePartRepositoryImpl implements SparePartRepository {
    @Override
    public Optional<SpareParts> findById(int id) {
        if (id <= 0) return Optional.empty();

        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            return Optional.ofNullable(session.createQuery(
                                    "FROM SparePartEntity s JOIN FETCH s.category WHERE s.id = :id", SparePartEntity.class)
                            .setParameter("id", id)
                            .uniqueResult())
                    .map(this::toDto);
        }
    }

    @Override
    public List<SpareParts> find(List<String> terms, SparePartCategory category, int page, int pageSize) {
        if (page < 0) return List.of();
        if (pageSize <= 0) {
            throw new IllegalArgumentException("pageSize must be greater than zero");
        }

        int idSearchIndex = SearchTermUtil.ifIdInSearchTermsGetIndex(terms, IdFormatter.Type.PART);
        if (idSearchIndex != -1) {
            String idSearchTerm = terms.get(idSearchIndex);
            int id = IdFormatter.getIdFromFormatedId(idSearchTerm);
            return findById(id).stream().toList();
        }

        StringBuilder queryString = new StringBuilder("FROM SparePartEntity s JOIN FETCH s.category WHERE 1=1");
        List<String> searchTerms = SearchTermUtil.normalizeForLikeLiteralTerms(terms);

        Map<String, Object> params = appendWhereClause(queryString, searchTerms, category);
        queryString.append(" ORDER BY s.id ASC");

        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            Query<SparePartEntity> query = session.createQuery(queryString.toString(), SparePartEntity.class);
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
    public long count(SparePartCategory category) {
        return count(List.of(), category);
    }

    @Override
    public long count(List<String> terms, SparePartCategory category) {
        StringBuilder queryString = new StringBuilder("SELECT COUNT(s.id) FROM SparePartEntity s WHERE 1=1");
        Map<String, Object> params = appendWhereClause(queryString, SearchTermUtil.normalizeForLikeLiteralTerms(terms), category);

        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            Query<Long> query = session.createQuery(queryString.toString(), Long.class);
            params.forEach(query::setParameter);
            return query.getSingleResult();
        }
    }

    @Override
    public boolean save(SpareParts sparePart) {
        Objects.requireNonNull(sparePart, "sparePart must not be null");
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                SparePartEntity sparePartEntity = toEntity(session, sparePart);
                session.persist(sparePartEntity);
                transaction.commit();
                sparePart.setId(sparePartEntity.getId());
                return true;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) transaction.rollback();
                throw new RuntimeException("Failed to save spare part.", exception);
            }
        }
    }

    @Override
    public boolean update(SpareParts sparePart) {
        Objects.requireNonNull(sparePart, "sparePart must not be null");
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                SparePartEntity sparePartEntity = session.find(SparePartEntity.class, sparePart.getId());
                if (sparePartEntity == null) {
                    throw new IllegalArgumentException("Spare part does not exist: " + sparePart.getId());
                }

                mapToEntity(session, sparePart, sparePartEntity);
                transaction.commit();
                return true;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) transaction.rollback();
                throw new RuntimeException("Failed to update spare part.", exception);
            }
        }
    }

    @Override
    public boolean deleteById(int id) {
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                SparePartEntity sparePartEntity = session.find(SparePartEntity.class, id);
                if (sparePartEntity == null) {
                    transaction.rollback();
                    return false;
                }

                session.remove(sparePartEntity);
                transaction.commit();
                return true;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) transaction.rollback();
                throw new RuntimeException("Failed to delete spare part.", exception);
            }
        }
    }

    @Override
    public int getNextId() {
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            int lastId = session.createQuery(
                            "SELECT COALESCE(MAX(s.id), 0) FROM SparePartEntity s", Integer.class)
                    .getSingleResult();
            return Math.addExact(lastId, 1);
        }
    }

    @Override
    public List<SpareParts> findLowStockSpareParts() {
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            List<SparePartEntity> lowStockSpareParts = session.createQuery(
                            "FROM SparePartEntity s JOIN FETCH s.category WHERE s.stockQuantity <= s.reorderLevel",
                            SparePartEntity.class)
                    .getResultList();
            return lowStockSpareParts.stream()
                    .map(this::toDto)
                    .toList();
        } catch (RuntimeException exception) {
            throw new RuntimeException("Failed to retrieve low stock spare parts.", exception);
        }
    }

    // Adds search and category filters to the query and returns their parameters.
    private Map<String, Object> appendWhereClause(StringBuilder queryString, List<String> terms, SparePartCategory category) {
        Map<String, Object> params = new HashMap<>();

        for (int i = 0; i < terms.size(); i++) {
            String paramKey = "term" + i;
            queryString
                    .append(" AND (lower(cast(s.id as String)) LIKE :").append(paramKey)
                    .append(" OR lower(s.name) LIKE :").append(paramKey)
                    .append(" OR lower(s.compatibleDevices) LIKE :").append(paramKey)
                    .append(" OR lower(s.category.name) LIKE :").append(paramKey)
                    .append(')');
            params.put(paramKey, terms.get(i));
        }

        if (category != null) {
            if (category.getId() == null || category.getId() <= 0) {
                throw new IllegalArgumentException("A valid spare part category is required");
            }
            queryString.append(" AND s.category.id = :categoryId");
            params.put("categoryId", category.getId());
        }

        return params;
    }

    // Converts a spare part entity and its category to the model representation.
    private SpareParts toDto(SparePartEntity sparePartEntity) {
        SparePartCategoryEntity categoryEntity = sparePartEntity.getCategory();
        SparePartCategory category = new SparePartCategory(categoryEntity.getId(), categoryEntity.getName());
        return new SpareParts(
                sparePartEntity.getId(),
                sparePartEntity.getName(),
                category,
                sparePartEntity.getCompatibleDevices(),
                sparePartEntity.getUnitPrice(),
                sparePartEntity.getStockQuantity(),
                sparePartEntity.getReorderLevel()
        );
    }

    // Creates a spare part entity and resolves its category in the current session.
    private SparePartEntity toEntity(Session session, SpareParts sparePart) {
        SparePartEntity sparePartEntity = new SparePartEntity();
        mapToEntity(session, sparePart, sparePartEntity);
        return sparePartEntity;
    }

    // Validates and maps the spare part's category and fields onto the entity.
    private void mapToEntity(Session session, SpareParts sparePart, SparePartEntity sparePartEntity) {
        SparePartCategory category = sparePart.getCategory();
        if (category == null || category.getId() == null || category.getId() <= 0) {
            throw new IllegalArgumentException("A valid spare part category is required");
        }

        SparePartCategoryEntity categoryEntity = session.find(SparePartCategoryEntity.class, category.getId());
        if (categoryEntity == null) {
            throw new IllegalArgumentException("Spare part category does not exist: " + category.getId());
        }

        sparePartEntity.setName(sparePart.getName());
        sparePartEntity.setCategory(categoryEntity);
        sparePartEntity.setCompatibleDevices(sparePart.getCompatibleDevices());
        sparePartEntity.setUnitPrice(sparePart.getUnitPrice());
        sparePartEntity.setStockQuantity(sparePart.getStockQuantity());
        sparePartEntity.setReorderLevel(sparePart.getReorderLevel());
    }
}