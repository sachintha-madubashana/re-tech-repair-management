package io.github.sachintha_madubashana.retech.retechrepairmanagement.service;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.DeviceType;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.DeviceTypeRepository;

import java.util.List;
import java.util.Optional;

public class DeviceTypeService {
    private final DeviceTypeRepository deviceTypeRepository;

    public DeviceTypeService(DeviceTypeRepository deviceTypeRepository) {
        this.deviceTypeRepository = deviceTypeRepository;
    }

    public List<DeviceType> findAll() {
        return deviceTypeRepository.findAll();
    }

    public Optional<DeviceType> findById(int id) {
        return deviceTypeRepository.findById(id);
    }
}