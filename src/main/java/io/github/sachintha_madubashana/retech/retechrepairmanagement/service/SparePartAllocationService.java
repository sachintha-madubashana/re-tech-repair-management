package io.github.sachintha_madubashana.retech.retechrepairmanagement.service;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.SparePartAllocation;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.SparePartAllocationRepository;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
public class SparePartAllocationService {
    private final SparePartAllocationRepository sparePartAllocationRepository;

    public SparePartAllocationService(SparePartAllocationRepository sparePartAllocationRepository) {
        this.sparePartAllocationRepository = sparePartAllocationRepository;
    }

    // Service methods
    public Result<SparePartAllocation> add(SparePartAllocation allocation) {
        String validationError = validate(allocation);
        if (validationError != null) {
            return Result.error("Invalid spare part allocation", validationError);
        }

        try {
            if (!sparePartAllocationRepository.add(allocation)) {
                return Result.error("Unable to add spare part allocation", "The spare part allocation could not be saved.");
            }
        } catch (RuntimeException exception) {
            log.error("Failed to add spare part allocation.", exception);
            return Result.error("Unable to add spare part allocation", "The spare part allocation could not be saved.");
        }

        return Result.success("Spare part allocation added successfully", "The allocation has been added.", allocation);
    }

    public Result<SparePartAllocation> update(SparePartAllocation allocation) {
        String validationError = validate(allocation);
        if (validationError != null) {
            return Result.error("Invalid spare part allocation", validationError);
        }
        if (allocation.getId() == null || allocation.getId() <= 0) {
            return Result.error("Invalid spare part allocation ID", "A valid allocation ID is required.");
        }

        try {
            if (!sparePartAllocationRepository.update(allocation)) {
                return Result.error("Spare part allocation not found", "An allocation with this ID does not exist.");
            }
        } catch (RuntimeException exception) {
            log.error("Failed to update spare part allocation.", exception);
            return Result.error("Unable to update spare part allocation", "The spare part allocation could not be updated.");
        }

        return Result.success("Spare part allocation updated successfully", "The allocation has been updated.", allocation);
    }

    public Result<Void> delete(int id) {
        if (id <= 0) {
            return Result.error("Invalid spare part allocation ID", "A valid allocation ID is required.");
        }

        try {
            if (!sparePartAllocationRepository.delete(id)) {
                return Result.error("Spare part allocation not found", "An allocation with this ID does not exist.");
            }
        } catch (RuntimeException exception) {
            log.error("Failed to delete spare part allocation.", exception);
            return Result.error("Unable to delete spare part allocation", "The spare part allocation could not be deleted.");
        }

        return Result.success("Spare part allocation deleted successfully", "The allocation has been deleted.");
    }

    public Result<List<SparePartAllocation>> findByRepairID(int repairID) {
        if (!isValidRepairId(repairID)) {
            return Result.error("Invalid repair ID", "A valid repair ID is required.");
        }

        try {
            return Result.success("Spare part allocations retrieved successfully",
                    sparePartAllocationRepository.findByRepairID(repairID));
        } catch (RuntimeException exception) {
            log.error("Failed to retrieve spare part allocations.", exception);
            return Result.error("Unable to retrieve spare part allocations", "Allocations for this repair could not be retrieved.");
        }
    }

    public Result<Long> countByRepairID(int repairID) {
        if (!isValidRepairId(repairID)) {
            return Result.error("Invalid repair ID", "A valid repair ID is required.");
        }

        try {
            return Result.success("Spare part allocation count retrieved successfully",
                    sparePartAllocationRepository.countByRepairID(repairID));
        } catch (RuntimeException exception) {
            log.error("Failed to retrieve spare part allocation count.", exception);
            return Result.error("Unable to retrieve spare part allocation count", "The allocation count could not be retrieved.");
        }
    }

    // Util methods
    private boolean isValidRepairId(int repairID) {
        return repairID > 0;
    }

    private String validate(SparePartAllocation allocation) {
        if (allocation == null) {
            return "Spare part allocation information is required.";
        }
        if (allocation.getRepairRecord() == null || allocation.getRepairRecord().getId() == null
                || allocation.getRepairRecord().getId() <= 0) {
            return "A valid repair record is required.";
        }
        if (allocation.getSparePart() == null || allocation.getSparePart().getId() == null
                || allocation.getSparePart().getId() <= 0) {
            return "A valid spare part is required.";
        }
        if (allocation.getQuantity() == null || allocation.getQuantity() <= 0) {
            return "Allocation quantity must be greater than zero.";
        }
        if (!isValidPrice(allocation.getRecordedUnitPrice())) {
            return "Recorded unit price must be non-negative and fit within 10 digits and 2 decimal places.";
        }
        if (!isValidPrice(allocation.getLineTotalPrice())) {
            return "Line total price must be non-negative and fit within 10 digits and 2 decimal places.";
        }
        BigDecimal expectedLineTotal = allocation.getRecordedUnitPrice().multiply(BigDecimal.valueOf(allocation.getQuantity()));
        if (expectedLineTotal.compareTo(allocation.getLineTotalPrice()) != 0) {
            return "Line total price must equal the recorded unit price multiplied by the quantity.";
        }
        return null;
    }

    private boolean isValidPrice(BigDecimal price) {
        return price != null && price.signum() >= 0 && price.scale() <= 2
                && price.precision() - price.scale() <= 8;
    }
}