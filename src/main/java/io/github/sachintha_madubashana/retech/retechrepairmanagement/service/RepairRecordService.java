package io.github.sachintha_madubashana.retech.retechrepairmanagement.service;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairRecord;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairStatus;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.RepairRepository;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.RepairRecordValidator;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.SearchTermUtil;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Slf4j
public class RepairRecordService {
    private final RepairRepository repairRepository;

    public RepairRecordService(RepairRepository repairRepository) {
        this.repairRepository = repairRepository;
    }

    // Service methods
    public int getNextId() {
        return repairRepository.getNextId();
    }

    public Result<List<RepairRecord>> find(String query, List<RepairStatus> statuses, int page, int pageSize) {
        if (page < 0 || pageSize <= 0) {
            return Result.error("Invalid pagination", "Page must be non-negative and page size must be greater than zero.");
        }

        return findRecords(query, statuses, null, null, page, pageSize);
    }

    public Result<List<RepairRecord>> find(String query, List<RepairStatus> statuses, LocalDate from, LocalDate to, int page, int pageSize) {
        if (page < 0 || pageSize <= 0) {
            return Result.error("Invalid pagination", "Page must be non-negative and page size must be greater than zero.");
        }

        if (from != null && to != null && to.isBefore(from)) {
            return Result.error("Invalid date range", "The 'to' date cannot be before the 'from' date.");
        }

        return findRecords(query, statuses, from, to, page, pageSize);
    }

    public Result<List<RepairRecord>> findByStatus(List<RepairStatus> status, int page, int pageSize) {
        return find(null, status, page, pageSize);
    }

    public Result<RepairRecord> register(RepairRecord repairRecord) {
        RepairRecordValidationError validationError = validateRegistration(repairRecord);
        if (validationError != null) {
            return Result.error(validationError.title(), validationError.message());
        }

        repairRecord.setBrand(repairRecord.getBrand().trim());
        repairRecord.setModel(repairRecord.getModel().trim());
        repairRecord.setSerialNumber(normalizeOptional(repairRecord.getSerialNumber()));
        repairRecord.setReportedFault(repairRecord.getReportedFault().trim());
        repairRecord.setDiagnosis(normalizeOptional(repairRecord.getDiagnosis()));
        repairRecord.setTechnicianNotes(normalizeOptional(repairRecord.getTechnicianNotes()));

        try {
            if (!repairRepository.save(repairRecord)) {
                return Result.error("Unable to register repair", "The repair record could not be saved.");
            }
        } catch (RuntimeException exception) {
            log.error("Failed to register repair record.", exception);
            return Result.error("Unable to register repair", "The repair record could not be saved.");
        }

        return Result.success(
                "Repair registered successfully",
                "The repair record has been registered.",
                repairRecord
        );
    }

    public Result<RepairRecord> update(RepairRecord repairRecord) {
        if (repairRecord == null) {
            return Result.error("Invalid repair record", "Repair record information is required.");
        }

        if (repairRecord.getId() == null || repairRecord.getId() <= 0) {
            return Result.error("Invalid repair record", "A valid repair record ID is required.");
        }

        if (repairRecord.getRepairStatus() == null) {
            return Result.error("Invalid repair status", "A repair status is required.");
        }

        String validationError = RepairRecordValidator.validateRequiredText(
                repairRecord.getRepairStatus().getStatus(), "Repair status", 30
        );
        if (validationError != null) {
            return Result.error("Invalid repair status", validationError);
        }

        if (RepairRecordValidator.isNegative(repairRecord.getFinalServiceCharge())) {
            return Result.error("Invalid service charge", "Service charge cannot be negative.");
        }

        repairRecord.setDiagnosis(normalizeOptional(repairRecord.getDiagnosis()));
        repairRecord.setTechnicianNotes(normalizeOptional(repairRecord.getTechnicianNotes()));
        repairRecord.getRepairStatus().setStatus(repairRecord.getRepairStatus().getStatus().trim());

        try {
            if (!repairRepository.update(repairRecord)) {
                return Result.error("Unable to update repair", "The repair record could not be updated.");
            }
        } catch (RuntimeException exception) {
            log.error("Failed to update repair record.", exception);
            return Result.error("Unable to update repair", "The repair record could not be updated.");
        }

        return Result.success(
                "Repair updated successfully",
                "The repair record has been updated.",
                repairRecord
        );
    }

    public Result<Long> getTotalCount(String query, List<RepairStatus> statuses) {
        return getTotalCount(query, statuses, null, null);
    }

    public Result<Long> getTotalCount(String query, List<RepairStatus> statuses, LocalDate from, LocalDate to) {
        if (from != null && to != null && to.isBefore(from)) {
            return Result.error("Invalid date range", "The 'to' date cannot be before the 'from' date.");
        }

        try {
            long count = repairRepository.count(
                    SearchTermUtil.toTerms(query),
                    statuses == null ? List.of() : statuses,
                    from,
                    to
            );
            return Result.success("Total count retrieved successfully", count);
        } catch (RuntimeException exception) {
            log.error("Failed to retrieve repair record count.", exception);
            return Result.error("Unable to retrieve total count", "The total count of repair records could not be retrieved.");
        }
    }

    public Result<Map<RepairStatus, Long>> getRepairCountByStatuses(List<RepairStatus> statuses, LocalDate from, LocalDate to) {
        if (from == null || to == null || to.isBefore(from)) {
            return Result.error("Invalid date range", "A valid 'from' and 'to' date is required to retrieve repair counts.");
        }

        try {
            Map<RepairStatus, Long> count = repairRepository.countByStatus(statuses, from, to);
            return Result.success("Repair count retrieved successfully", count);
        } catch (RuntimeException exception) {
            log.error("Failed to retrieve repair counts by status.", exception);
            return Result.error("Unable to retrieve repair count", "The count of repair records could not be retrieved.");
        }
    }

    // Util methods
    private Result<List<RepairRecord>> findRecords(
            String query,
            List<RepairStatus> statuses,
            LocalDate from,
            LocalDate to,
            int page,
            int pageSize
    ) {
        try {
            List<RepairRecord> records = repairRepository.find(
                    SearchTermUtil.toTerms(query),
                    statuses == null ? List.of() : statuses,
                    from,
                    to,
                    page,
                    pageSize
            );
            if (records == null) {
                return Result.error("Unable to retrieve repair records", "Repair records could not be retrieved.");
            }
            return Result.success("Repair records retrieved successfully", records);
        } catch (RuntimeException exception) {
            log.error("Failed to retrieve repair records.", exception);
            return Result.error("Unable to retrieve repair records", "Repair records could not be retrieved.");
        }
    }

    private String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private RepairRecordValidationError validateRegistration(RepairRecord repairRecord) {
        if (repairRecord == null) {
            return new RepairRecordValidationError("Invalid repair record", "Repair record information is required.");
        }
        if (repairRecord.getCustomer() == null || repairRecord.getCustomer().getId() <= 0) {
            return new RepairRecordValidationError("Invalid customer", "A valid customer is required.");
        }
        if (repairRecord.getCreatedBy() == null || repairRecord.getCreatedBy().username() == null
                || repairRecord.getCreatedBy().username().isBlank()) {
            return new RepairRecordValidationError("Invalid user", "A valid user is required to register the repair.");
        }
        if (repairRecord.getDeviceType() == null || repairRecord.getDeviceType().getId() == null
                || repairRecord.getDeviceType().getId() <= 0) {
            return new RepairRecordValidationError("Invalid device type", "A valid device type is required.");
        }
        if (repairRecord.getTechnician() == null || repairRecord.getTechnician().getId() == null
                || repairRecord.getTechnician().getId() <= 0) {
            return new RepairRecordValidationError("Invalid technician", "A valid technician is required.");
        }
        if (repairRecord.getRepairStatus() == null || repairRecord.getRepairStatus().getStatus() == null
                || repairRecord.getRepairStatus().getStatus().isBlank()) {
            return new RepairRecordValidationError("Invalid repair status", "A valid repair status is required.");
        }

        String validationError = RepairRecordValidator.validateRequiredText(repairRecord.getBrand(), "Brand", 50);
        if (validationError != null) {
            return new RepairRecordValidationError("Invalid brand", validationError);
        }
        validationError = RepairRecordValidator.validateRequiredText(repairRecord.getModel(), "Model", 50);
        if (validationError != null) {
            return new RepairRecordValidationError("Invalid model", validationError);
        }
        validationError = RepairRecordValidator.validateRequiredText(repairRecord.getReportedFault(), "Reported fault");
        if (validationError != null) {
            return new RepairRecordValidationError("Invalid reported fault", validationError);
        }
        validationError = RepairRecordValidator.validateOptionalText(repairRecord.getSerialNumber(), "Serial number", 50);
        if (validationError != null) {
            return new RepairRecordValidationError("Invalid serial number", validationError);
        }
        if (repairRecord.getReceivedDate() != null && repairRecord.getEstimatedCompletionDate() != null
                && repairRecord.getEstimatedCompletionDate().isBefore(repairRecord.getReceivedDate())) {
            return new RepairRecordValidationError(
                    "Invalid completion date",
                    "Estimated completion date cannot be before the received date."
            );
        }
        if (RepairRecordValidator.isNegative(repairRecord.getEstimatedServiceCharge())
                || RepairRecordValidator.isNegative(repairRecord.getFinalServiceCharge())) {
            return new RepairRecordValidationError("Invalid service charge", "Service charges cannot be negative.");
        }
        return null;
    }

    // Holds validation error details
    private record RepairRecordValidationError(String title, String message) {
    }
}
