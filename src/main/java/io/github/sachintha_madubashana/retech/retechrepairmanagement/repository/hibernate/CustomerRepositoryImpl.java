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
            CustomerEntity customerEntity = session.find(CustomerEntity.class, id);
            if (customerEntity != null) return Optional.of(toDto(customerEntity));
            return Optional.empty();
        }
    }

    @Override
    public boolean existsById(int id) {
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            return session.find(CustomerEntity.class, id) != null;
        }
    }

    @Override
    public List<Customer> find(List<String> terms, int page, int pageSize) {
        if (pageSize <= 0) {
            throw new IllegalArgumentException("pageSize must be greater than zero");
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

    private List<String> normalizeTerms(List<String> terms) {
        if (terms == null) {
            return List.of();
        }
        return terms.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(term -> !term.isEmpty())
                .map(term -> "%" + term.toLowerCase(Locale.ROOT) + "%")
                .toList();
    }

    private Map<String, Object> appendWhereClause(StringBuilder queryString, List<String> terms) {
        Map<String, Object> params = new HashMap<>();

        for (int i = 0; i < terms.size(); i++) {
            if (terms.get(i) == null || terms.get(i).isBlank()) continue;
            String paramKey = "term" + i;
            queryString
                    .append(" AND (lower(cast(c.id as String)) LIKE :").append(paramKey)
                    .append(" OR lower(c.name) LIKE :").append(paramKey).append("_name")
                    .append(" OR lower(c.email) LIKE :").append(paramKey).append("_email")
                    .append(" OR lower(c.phone) LIKE :").append(paramKey).append("_phone")
                    .append(')');
            params.put(paramKey, terms.get(i));
            params.put(paramKey + "_name", terms.get(i));
            params.put(paramKey + "_email", terms.get(i));
            params.put(paramKey + "_phone", terms.get(i));
        }
        return params;
    }

    private Customer toDto(CustomerEntity customerEntity) {
        return modelMapper.map(customerEntity, Customer.class);
    }

    private CustomerEntity toEntity(Customer customer) {
        return modelMapper.map(customer, CustomerEntity.class);
    }
}