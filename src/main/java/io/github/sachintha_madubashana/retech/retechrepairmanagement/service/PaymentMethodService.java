package io.github.sachintha_madubashana.retech.retechrepairmanagement.service;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.PaymentMethod;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.PaymentMethodRepository;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class PaymentMethodService {
    private final PaymentMethodRepository paymentMethodRepository;

    public PaymentMethodService(PaymentMethodRepository paymentMethodRepository) {
        this.paymentMethodRepository = paymentMethodRepository;
    }

    public Result<List<PaymentMethod>> findAll() {
        try {
            List<PaymentMethod> paymentMethods = paymentMethodRepository.findAll();
            if (paymentMethods == null) {
                return Result.error("Unable to retrieve payment methods", "Payment methods could not be retrieved.");
            }
            return Result.success("Payment methods retrieved successfully", paymentMethods);
        } catch (RuntimeException exception) {
            log.error("Failed to retrieve payment methods.", exception);
            return Result.error("Unable to retrieve payment methods", "Payment methods could not be retrieved.");
        }
    }
}