package io.github.sachintha_madubashana.retech.retechrepairmanagement.service;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.SparePartCategory;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.SpareParts;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.SparePartRepository;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.SearchTermUtil;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
public class SparePartService {
    private final SparePartRepository sparePartRepository;

    public SparePartService(SparePartRepository sparePartRepository) {
        this.sparePartRepository = sparePartRepository;
    }

    // Service methods
    public Result<SpareParts> findById(int id) {
        if (id <= 0) {
            return Result.error("Invalid spare part ID", "A valid spare part ID is required.");
        }

        try {
            return sparePartRepository.findById(id)
                    .map(sparePart -> Result.success("Spare part retrieved successfully", sparePart))
                    .orElseGet(() -> Result.error("Spare part not found", "A spare part with this ID does not exist."));
        } catch (RuntimeException exception) {
            log.error("Failed to retrieve spare part.", exception);
            return Result.error("Unable to retrieve spare part", "The spare part could not be retrieved.");
        }
    }

    public Result<List<SpareParts>> find(String query, SparePartCategory category, int page, int pageSize) {
        List<String> searchTerms = SearchTermUtil.toTerms(query);
        try {
            return Result.success("Spare parts retrieved successfully", sparePartRepository.find(searchTerms, category, page, pageSize));
        } catch (RuntimeException exception) {
            log.error("Failed to retrieve spare parts.", exception);
            return Result.error("Unable to retrieve spare parts", "Spare parts could not be retrieved.");
        }
    }

    public Result<Long> count(String query, SparePartCategory category) {
        try {
            return Result.success("Spare part count retrieved successfully", sparePartRepository.count(SearchTermUtil.toTerms(query), category));
        } catch (RuntimeException exception) {
            log.error("Failed to retrieve spare part count.", exception);
            return Result.error("Unable to retrieve spare part count", "The spare part count could not be retrieved.");
        }
    }

    public Result<Long> count(SparePartCategory category) {
        try {
            return Result.success("Spare part count retrieved successfully", sparePartRepository.count(category));
        } catch (RuntimeException exception) {
            log.error("Failed to retrieve spare part count.", exception);
            return Result.error("Unable to retrieve spare part count", "The spare part count could not be retrieved.");
        }
    }

    public Result<Integer> getNextId() {
        try {
            return Result.success("Next spare part ID retrieved successfully", sparePartRepository.getNextId());
        } catch (RuntimeException exception) {
            log.error("Failed to retrieve next spare part ID.", exception);
            return Result.error("Unable to retrieve next spare part ID", "The next spare part ID could not be retrieved.");
        }
    }

    public Result<SpareParts> register(SpareParts sparePart) {
        String validationError = validate(sparePart);
        if (validationError != null) {
            return Result.error("Invalid spare part", validationError);
        }

        normalize(sparePart);
        try {
            if (!sparePartRepository.save(sparePart)) {
                return Result.error("Unable to add spare part", "The spare part could not be saved.");
            }
        } catch (RuntimeException exception) {
            log.error("Failed to register spare part.", exception);
            return Result.error("Unable to add spare part", "The spare part could not be saved.");
        }

        return Result.success("Spare part added successfully", "The new spare part has been added.", sparePart);
    }

    public Result<SpareParts> update(SpareParts sparePart) {
        String validationError = validate(sparePart);
        if (validationError != null) {
            return Result.error("Invalid spare part", validationError);
        }
        if (sparePart.getId() == null || sparePart.getId() <= 0) {
            return Result.error("Invalid spare part ID", "A valid spare part ID is required.");
        }

        normalize(sparePart);
        try {
            if (sparePartRepository.findById(sparePart.getId()).isEmpty()) {
                return Result.error("Spare part not found", "A spare part with this ID does not exist.");
            }
            if (!sparePartRepository.update(sparePart)) {
                return Result.error("Unable to update spare part", "The spare part could not be updated.");
            }
        } catch (RuntimeException exception) {
            log.error("Failed to update spare part.", exception);
            return Result.error("Unable to update spare part", "The spare part could not be updated.");
        }

        return Result.success("Spare part updated successfully", "Spare part information has been updated.", sparePart);
    }

    public Result<Void> deleteById(int id) {
        if (id <= 0) {
            return Result.error("Invalid spare part ID", "A valid spare part ID is required.");
        }

        try {
            if (!sparePartRepository.deleteById(id)) {
                return Result.error("Spare part not found", "A spare part with this ID does not exist.");
            }
        } catch (RuntimeException exception) {
            log.error("Failed to delete spare part.", exception);
            return Result.error("Unable to delete spare part", "The spare part could not be deleted.");
        }

        return Result.success("Spare part deleted successfully", "The spare part has been deleted.");
    }

    public Result<List<SpareParts>> findLowStockSpareParts() {
        try {
            List<SpareParts> lowStockSpareParts = sparePartRepository.findLowStockSpareParts();
            return Result.success("Low stock spare parts retrieved successfully", lowStockSpareParts);
        } catch (RuntimeException exception) {
            log.error("Failed to retrieve low stock spare parts.", exception);
            return Result.error("Unable to retrieve low stock spare parts", "Low stock spare parts could not be retrieved.");
        }
    }

    // Util methods
    private String validate(SpareParts sparePart) {
        if (sparePart == null) {
            return "Spare part information is required.";
        }
        if (sparePart.getName() == null || sparePart.getName().isBlank() || sparePart.getName().trim().length() > 100) {
            return "A spare part name of 1 to 100 characters is required.";
        }
        SparePartCategory category = sparePart.getCategory();
        if (category == null || category.getId() == null || category.getId() <= 0) {
            return "A valid spare part category is required.";
        }
        if (sparePart.getCompatibleDevices() != null && sparePart.getCompatibleDevices().length() > 100) {
            return "Compatible devices cannot exceed 100 characters.";
        }
        BigDecimal unitPrice = sparePart.getUnitPrice();
        if (unitPrice == null || unitPrice.signum() < 0 || unitPrice.scale() > 2
                || unitPrice.precision() - unitPrice.scale() > 8) {
            return "Unit price must be non-negative and fit within 10 digits and 2 decimal places.";
        }
        if (sparePart.getStockQuantity() == null || sparePart.getStockQuantity() < 0) {
            return "Stock quantity must be a non-negative number.";
        }
        if (sparePart.getReorderLevel() == null || sparePart.getReorderLevel() < 0) {
            return "Reorder level must be a non-negative number.";
        }
        return null;
    }

    private void normalize(SpareParts sparePart) {
        sparePart.setName(sparePart.getName().trim());
        String compatibleDevices = sparePart.getCompatibleDevices();
        sparePart.setCompatibleDevices(compatibleDevices == null || compatibleDevices.isBlank() ? null : compatibleDevices.trim());
    }
}