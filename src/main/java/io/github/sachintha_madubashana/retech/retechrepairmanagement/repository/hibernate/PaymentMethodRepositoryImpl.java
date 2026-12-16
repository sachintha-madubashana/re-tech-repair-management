package io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.hibernate;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.HibernateSessionFactory;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.PaymentMethodEntity;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.PaymentMethod;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.PaymentMethodRepository;
import org.hibernate.Session;

import java.util.List;

public class PaymentMethodRepositoryImpl implements PaymentMethodRepository {
    @Override
    public List<PaymentMethod> findAll() {
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            return session.createQuery("FROM PaymentMethodEntity p ORDER BY p.id", PaymentMethodEntity.class)
                    .getResultList()
                    .stream()
                    .map(this::toDto)
                    .toList();
        }
    }

    // Converts a payment method entity to the model representation.
    private PaymentMethod toDto(PaymentMethodEntity paymentMethodEntity) {
        return new PaymentMethod(paymentMethodEntity.getId(), paymentMethodEntity.getMethod());
    }
}