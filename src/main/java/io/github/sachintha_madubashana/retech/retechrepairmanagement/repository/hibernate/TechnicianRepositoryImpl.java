package io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.hibernate;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.HibernateSessionFactory;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.TechnicianEntity;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Technician;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.TechnicianRepository;
import org.hibernate.Session;
import org.modelmapper.ModelMapper;

import java.util.List;
import java.util.Optional;

public class TechnicianRepositoryImpl implements TechnicianRepository {
    private final ModelMapper modelMapper = new ModelMapper();

    @Override
    public List<Technician> findAll() {
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            return session.createQuery("FROM TechnicianEntity t ORDER BY t.id", TechnicianEntity.class)
                    .getResultList()
                    .stream()
                    .map(this::toDto)
                    .toList();
        }
    }

    @Override
    public Optional<Technician> findById(int id) {
        if (id <= 0) return Optional.empty();

        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            TechnicianEntity technicianEntity = session.find(TechnicianEntity.class, id);
            if (technicianEntity != null) return Optional.of(toDto(technicianEntity));
        }

        return Optional.empty();
    }

    private Technician toDto(TechnicianEntity technicianEntity) {
        return modelMapper.map(technicianEntity, Technician.class);
    }
}