package io.github.sachintha_madubashana.retech.retechrepairmanagement.repository;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository {
    Optional<Customer> findById(int id);

    boolean existsById(int id);

    List<Customer> find(List<String> terms, int page, int pageSize);

    long count(List<String> terms);

    boolean save(Customer customer);

    boolean update(Customer customer);

    boolean deleteById(int id);

    int getNextId();
}