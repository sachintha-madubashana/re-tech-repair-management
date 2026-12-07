package io.github.sachintha_madubashana.retech.retechrepairmanagement.repository;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.DeviceType;

import java.util.List;
import java.util.Optional;

public interface DeviceTypeRepository {
    List<DeviceType> findAll();
    Optional<DeviceType> findById(int id);
}