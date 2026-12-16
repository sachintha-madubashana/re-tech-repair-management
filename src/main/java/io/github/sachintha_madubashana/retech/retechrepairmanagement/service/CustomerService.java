package io.github.sachintha_madubashana.retech.retechrepairmanagement.service;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Customer;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.CustomerRepository;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.CustomerValidator;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.SearchTermUtil;

import java.util.List;

public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<Customer> find(String query, int page, int pageSize) {
        List<String> searchTerms = query.isEmpty() ? List.of() : List.of(query.split("\\s+"));
        return customerRepository.find(searchTerms, page, pageSize);
    }

    public long count(String query) {
        List<String> searchTerms = SearchTermUtil.toTerms(query);
        return customerRepository.count(searchTerms);
    }

    public int getNextId() {
        return customerRepository.getNextId();
    }

    public String formatCustomerId(int id) {
        return "CUS-%05d".formatted(id);
    }

    public Result<Customer> register(Customer customer) {
        if (customer == null) {
            return Result.error("Invalid customer", "Customer information is required.");
        }

        String validationError = CustomerValidator.validateName(customer.getName());
        if (validationError != null) {
            return Result.error("Invalid customer name", validationError);
        }

        validationError = CustomerValidator.validateEmail(customer.getEmail());
        if (validationError != null) {
            return Result.error("Invalid customer email", validationError);
        }

        validationError = CustomerValidator.validatePhone(customer.getPhone());
        if (validationError != null) {
            return Result.error("Invalid customer phone", validationError);
        }

        validationError = CustomerValidator.validateAddress(customer.getAddress());
        if (validationError != null) {
            return Result.error("Invalid customer address", validationError);
        }

        customer.setName(customer.getName().trim());
        customer.setEmail(normalizeOptional(customer.getEmail()));
        customer.setPhone(customer.getPhone().trim());
        customer.setAddress(normalizeOptional(customer.getAddress()));

        try {
            customerRepository.save(customer);
        } catch (RuntimeException _) {
            return Result.error("Unable to add customer", "The customer could not be saved.");
        }

        return Result.success(
                "Customer added successfully",
                "The new customer has been added.",
                customer
        );
    }

    public Result<Customer> update(Customer customer) {
        if (customer == null) {
            return Result.error("Invalid customer", "Customer information is required.");
        }

        if (customer.getId() <= 0) {
            return Result.error("Invalid customer ID", "A valid customer ID is required.");
        }

        String validationError = CustomerValidator.validateName(customer.getName());
        if (validationError != null) {
            return Result.error("Invalid customer name", validationError);
        }

        validationError = CustomerValidator.validateEmail(customer.getEmail());
        if (validationError != null) {
            return Result.error("Invalid customer email", validationError);
        }

        validationError = CustomerValidator.validatePhone(customer.getPhone());
        if (validationError != null) {
            return Result.error("Invalid customer phone", validationError);
        }

        validationError = CustomerValidator.validateAddress(customer.getAddress());
        if (validationError != null) {
            return Result.error("Invalid customer address", validationError);
        }

        customer.setName(customer.getName().trim());
        customer.setEmail(normalizeOptional(customer.getEmail()));
        customer.setPhone(customer.getPhone().trim());
        customer.setAddress(normalizeOptional(customer.getAddress()));

        try {
            if (!customerRepository.existsById(customer.getId())) {
                return Result.error("Customer not found", "A customer with this ID does not exist.");
            }
            if (!customerRepository.update(customer)) {
                return Result.error("Unable to update customer", "The customer could not be updated.");
            }
        } catch (RuntimeException _) {
            return Result.error("Unable to update customer", "The customer could not be updated.");
        }

        return Result.success(
                "Customer updated successfully",
                "Customer information has been updated.",
                customer
        );
    }

    // Helper methods
    private static String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
