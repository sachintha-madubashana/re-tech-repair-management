package io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.hibernate;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.HibernateSessionFactory;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.DeviceTypeEntity;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.DeviceType;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.DeviceTypeRepository;
import org.hibernate.Session;
import org.modelmapper.ModelMapper;

import java.util.List;
import java.util.Optional;

public class DeviceTypeRepositoryImpl implements DeviceTypeRepository {
    private final ModelMapper modelMapper = new ModelMapper();

    public DeviceTypeRepositoryImpl() {
        modelMapper.typeMap(DeviceTypeEntity.class, DeviceType.class)
                .addMapping(DeviceTypeEntity::getType, DeviceType::setName);
    }

    @Override
    public List<DeviceType> findAll() {
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            return session.createQuery("FROM DeviceTypeEntity d ORDER BY d.id", DeviceTypeEntity.class)
                    .getResultList()
                    .stream()
                    .map(this::toDto)
                    .toList();
        }
    }

    @Override
    public Optional<DeviceType> findById(int id) {
        if (id <= 0) return Optional.empty();

        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            DeviceTypeEntity deviceTypeEntity = session.find(DeviceTypeEntity.class, id);
            if (deviceTypeEntity != null) return Optional.of(toDto(deviceTypeEntity));
        }

        return Optional.empty();
    }

    private DeviceType toDto(DeviceTypeEntity deviceTypeEntity) {
        return modelMapper.map(deviceTypeEntity, DeviceType.class);
    }
}