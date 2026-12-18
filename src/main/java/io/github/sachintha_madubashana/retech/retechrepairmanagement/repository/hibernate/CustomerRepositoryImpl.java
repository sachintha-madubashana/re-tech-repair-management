package io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.hibernate;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.HibernateSessionFactory;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.CustomerEntity;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Customer;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.CustomerRepository;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.SearchTermUtil;
import org.hibernate.Session;
import org.modelmapper.ModelMapper;

import java.util.*;

public class CustomerRepositoryImpl implements CustomerRepository {
    private final ModelMapper modelMapper = new ModelMapper();

    public CustomerRepositoryImpl() {
        modelMapper.typeMap(Customer.class, CustomerEntity.class);
    }

    @Override
    public Optional<Customer> findById(int id) {
        if (id <= 0) return Optional.empty();

        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            return Optional.ofNullable(session.find(CustomerEntity.class, id))
                    .map(this::toDto);
        }
    }

    @Override
    public boolean existsById(int id) {
        return findById(id).isPresent();
    }

    @Override
    public List<Customer> find(List<String> terms, int page, int pageSize) {
        if (pageSize <= 0) {
            throw new IllegalArgumentException("pageSize must be greater than zero");
        }

        int idSearchIndex = ifIdSearchGetTerm(terms);
        if (idSearchIndex != -1) {
            String idSearchTerm = terms.get(idSearchIndex);
            int id = Integer.parseInt(idSearchTerm.replaceAll("\\D", ""));
            return findById(id).stream().toList();
        }

        StringBuilder queryString = new StringBuilder("FROM CustomerEntity c WHERE 1=1");

        List<String> searchTerms = SearchTermUtil.normalizeForLike(terms);
        Map<String, Object> params = appendWhereClause(queryString, searchTerms);

        queryString.append(" ORDER BY c.id");

        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            var query = session.createQuery(queryString.toString(), CustomerEntity.class);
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
    public long count(List<String> terms) {
        StringBuilder queryString = new StringBuilder("SELECT COUNT(c.id) FROM CustomerEntity c WHERE 1=1");
        List<String> searchTerms = SearchTermUtil.normalizeForLike(terms);
        Map<String, Object> params = appendWhereClause(queryString, searchTerms);

        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            var query = session.createQuery(queryString.toString(), Long.class);
            params.forEach(query::setParameter);
            return query.getSingleResult();
        }
    }

    @Override
    public boolean save(Customer customer) {
        Objects.requireNonNull(customer, "customer must not be null");
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            var transaction = session.beginTransaction();
            try {
                CustomerEntity customerEntity = toEntity(customer);
                session.persist(customerEntity);
                transaction.commit();
                customer.setId(customerEntity.getId());
                return true;
            } catch (RuntimeException exception) {
                if (transaction != null && transaction.isActive()) transaction.rollback();
                throw exception;
            }
        }
    }

    @Override
    public boolean update(Customer customer) {
        Objects.requireNonNull(customer, "customer must not be null");
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            var transaction = session.beginTransaction();
            try {
                CustomerEntity customerEntity = session.find(CustomerEntity.class, customer.getId());
                if (customerEntity == null) {
                    throw new IllegalArgumentException("Customer does not exist: " + customer.getId());
                }
                modelMapper.map(customer, customerEntity);
                transaction.commit();
                return true;
            } catch (RuntimeException exception) {
                if (transaction != null && transaction.isActive()) transaction.rollback();
                throw exception;
            }
        }
    }

    @Override
    public boolean deleteById(int id) {
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            var transaction = session.beginTransaction();
            try {
                CustomerEntity customerEntity = session.find(CustomerEntity.class, id);
                if (customerEntity != null) {
                    session.remove(customerEntity);
                }
                transaction.commit();
                return true;
            } catch (RuntimeException exception) {
                if (transaction != null && transaction.isActive()) transaction.rollback();
                throw exception;
            }
        }
    }

    @Override
    public int getNextId() {
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            int lastId = session.createQuery("SELECT COALESCE(MAX(c.id), 0) FROM CustomerEntity c", Integer.class)
                    .getSingleResult();
            return Math.addExact(lastId, 1);
        }
    }

    // Helper method to append WHERE clause for search terms
    private Map<String, Object> appendWhereClause(StringBuilder queryString, List<String> terms) {
        Map<String, Object> params = new HashMap<>();

        for (int i = 0; i < terms.size(); i++) {
            if (terms.get(i) == null || terms.get(i).isBlank()) continue;
            String paramKey = "term" + i;
            queryString
                    .append(" AND (lower(cast(c.id as String)) LIKE :").append(paramKey)
                    .append(" OR lower(c.name) LIKE :").append(paramKey)
                    .append(" OR lower(c.email) LIKE :").append(paramKey)
                    .append(" OR lower(c.phone) LIKE :").append(paramKey)
                    .append(')');
            params.put(paramKey, terms.get(i));
        }
        return params;
    }

    private Integer ifIdSearchGetTerm(List<String> terms) {
        if (terms.isEmpty()) return -1;
        for (String term : terms) {
            if (term == null || term.isBlank()) return -1;

            if (term.matches("%?[cC]\\d+%?")) return terms.indexOf(term);
        }
        return -1;
    }

    // Helper methods to convert between Customer and CustomerEntity
    private Customer toDto(CustomerEntity customerEntity) {
        return modelMapper.map(customerEntity, Customer.class);
    }

    private CustomerEntity toEntity(Customer customer) {
        return modelMapper.map(customer, CustomerEntity.class);
    }
}