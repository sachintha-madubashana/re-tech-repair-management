package io.github.sachintha_madubashana.retech.retechrepairmanagement.repository;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.PaymentMethod;

import java.util.List;

public interface PaymentMethodRepository {
    List<PaymentMethod> findAll();
}