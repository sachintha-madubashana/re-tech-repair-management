package io.github.sachintha_madubashana.retech.retechrepairmanagement.service;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Technician;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.TechnicianRepository;

import java.util.List;

public class TechnicianService {
    private final TechnicianRepository technicianRepository;

    public TechnicianService(TechnicianRepository technicianRepository) {
        this.technicianRepository = technicianRepository;
    }

    // Service methods
    public Result<List<Technician>> findAll() {
        try {
            return Result.success("Technicians retrieved successfully", technicianRepository.findAll());
        } catch (RuntimeException _) {
            return Result.error("Unable to retrieve technicians", "Technicians could not be retrieved.");
        }
    }

    public Result<Technician> findById(int id) {
        if (id <= 0) {
            return Result.error("Invalid technician ID", "A valid technician ID is required.");
        }

        try {
            return technicianRepository.findById(id)
                    .map(technician -> Result.success("Technician retrieved successfully", technician))
                    .orElseGet(() -> Result.error("Technician not found", "A technician with this ID does not exist."));
        } catch (RuntimeException _) {
            return Result.error("Unable to retrieve technician", "The technician could not be retrieved.");
        }
    }
}