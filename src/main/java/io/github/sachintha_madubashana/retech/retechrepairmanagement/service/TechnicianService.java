package io.github.sachintha_madubashana.retech.retechrepairmanagement.service;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Technician;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.TechnicianRepository;

import java.util.List;
import java.util.Optional;

public class TechnicianService {
    private final TechnicianRepository technicianRepository;

    public TechnicianService(TechnicianRepository technicianRepository) {
        this.technicianRepository = technicianRepository;
    }

    public List<Technician> findAll() {
        return technicianRepository.findAll();
    }

    public Optional<Technician> findById(int id) {
        return technicianRepository.findById(id);
    }
}