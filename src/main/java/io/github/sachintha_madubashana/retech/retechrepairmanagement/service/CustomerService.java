package io.github.sachintha_madubashana.retech.retechrepairmanagement.service;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Customer;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.CustomerRepository;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.CustomerValidator;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.SearchTermUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // Service methods
    public List<Customer> find(String query, int page, int pageSize) {
        List<String> searchTerms = SearchTermUtil.toTerms(query);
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
        return "C%05d".formatted(id);
    }

    public Result<Customer> register(Customer customer) {
        if (customer == null) {
            return Result.error("Invalid customer", "Customer information is required.");
        }

        CustomerValidationError validationError = validateAndNormalize(customer);
        if (validationError != null) {
            return Result.error(validationError.title(), validationError.message());
        }

        try {
            customerRepository.save(customer);
        } catch (RuntimeException exception) {
            log.error("Failed to register customer.", exception);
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

        CustomerValidationError validationError = validateAndNormalize(customer);
        if (validationError != null) {
            return Result.error(validationError.title(), validationError.message());
        }

        try {
            if (!customerRepository.existsById(customer.getId())) {
                return Result.error("Customer not found", "A customer with this ID does not exist.");
            }
            if (!customerRepository.update(customer)) {
                return Result.error("Unable to update customer", "The customer could not be updated.");
            }
        } catch (RuntimeException exception) {
            log.error("Failed to update customer.", exception);
            return Result.error("Unable to update customer", "The customer could not be updated.");
        }

        return Result.success(
                "Customer updated successfully",
                "Customer information has been updated.",
                customer
        );
    }

    // Utility methods
    private CustomerValidationError validateAndNormalize(Customer customer) {
        String validationError = CustomerValidator.validateName(customer.getName());
        if (validationError != null) {
            return new CustomerValidationError("Invalid customer name", validationError);
        }

        validationError = CustomerValidator.validateEmail(customer.getEmail());
        if (validationError != null) {
            return new CustomerValidationError("Invalid customer email", validationError);
        }

        validationError = CustomerValidator.validatePhone(customer.getPhone());
        if (validationError != null) {
            return new CustomerValidationError("Invalid customer phone", validationError);
        }

        validationError = CustomerValidator.validateAddress(customer.getAddress());
        if (validationError != null) {
            return new CustomerValidationError("Invalid customer address", validationError);
        }

        customer.setName(customer.getName().trim());
        customer.setEmail(normalizeOptional(customer.getEmail()));
        customer.setPhone(customer.getPhone().trim());
        customer.setAddress(normalizeOptional(customer.getAddress()));
        return null;
    }

    private static String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private record CustomerValidationError(String title, String message) {
    }
}
