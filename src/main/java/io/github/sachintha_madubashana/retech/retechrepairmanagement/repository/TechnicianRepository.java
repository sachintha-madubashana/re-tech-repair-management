package io.github.sachintha_madubashana.retech.retechrepairmanagement.repository;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Technician;

import java.util.List;
import java.util.Optional;

public interface TechnicianRepository {
    List<Technician> findAll();
    Optional<Technician> findById(int id);
}