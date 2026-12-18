package io.github.sachintha_madubashana.retech.retechrepairmanagement.service;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.SparePartCategory;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.SparePartCategoryRepository;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class SparePartCategoryService {
    private final SparePartCategoryRepository sparePartCategoryRepository;

    public SparePartCategoryService(SparePartCategoryRepository sparePartCategoryRepository) {
        this.sparePartCategoryRepository = sparePartCategoryRepository;
    }

    // Service methods
    public Result<List<SparePartCategory>> findAll() {
        try {
            return Result.success("Spare part categories retrieved successfully", sparePartCategoryRepository.findAll());
        } catch (RuntimeException exception) {
            log.error("Failed to retrieve spare part categories.", exception);
            return Result.error("Unable to retrieve spare part categories", "Spare part categories could not be retrieved.");
        }
    }

    public Result<SparePartCategory> findById(int id) {
        if (id <= 0) {
            return Result.error("Invalid spare part category ID", "A valid spare part category ID is required.");
        }

        try {
            return sparePartCategoryRepository.findById(id)
                    .map(category -> Result.success("Spare part category retrieved successfully", category))
                    .orElseGet(() -> Result.error("Spare part category not found", "A category with this ID does not exist."));
        } catch (RuntimeException exception) {
            log.error("Failed to retrieve spare part category.", exception);
            return Result.error("Unable to retrieve spare part category", "The spare part category could not be retrieved.");
        }
    }
}