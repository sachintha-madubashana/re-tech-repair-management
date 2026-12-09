package io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.hibernate;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.HibernateSessionFactory;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.SparePartCategoryEntity;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.SparePartCategory;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.SparePartCategoryRepository;
import org.hibernate.Session;
import org.modelmapper.ModelMapper;

import java.util.List;
import java.util.Optional;

public class SparePartCategoryRepositoryImpl implements SparePartCategoryRepository {
    @Override
    public List<SparePartCategory> findAll() {
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            return session.createQuery("FROM SparePartCategoryEntity c ORDER BY c.id", SparePartCategoryEntity.class)
                    .getResultList()
                    .stream()
                    .map(this::toDto)
                    .toList();
        }
    }

    @Override
    public Optional<SparePartCategory> findById(int id) {
        if (id <= 0) return Optional.empty();

        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            SparePartCategoryEntity categoryEntity = session.find(SparePartCategoryEntity.class, id);
            if (categoryEntity != null) return Optional.of(toDto(categoryEntity));
        }

        return Optional.empty();
    }

    private SparePartCategory toDto(SparePartCategoryEntity categoryEntity) {
        return new ModelMapper().map(categoryEntity, SparePartCategory.class);
    }
}