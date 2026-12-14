package io.github.sachintha_madubashana.retech.retechrepairmanagement.repository;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairRecord;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface RepairRepository {
    Optional<RepairRecord> findById(int id);
    boolean existsById(int id);
    List<RepairRecord> find(List<String> terms, List<RepairStatus> statuses, LocalDate from, LocalDate to, int page, int pageSize);
    long count(List<String> terms, List<RepairStatus> statuses, LocalDate from, LocalDate to);
    Map<RepairStatus, Long> countByStatus(List<RepairStatus> statuses, LocalDate from, LocalDate to);
    boolean save(RepairRecord repairRecord);
    boolean update(RepairRecord repairRecord);
    boolean deleteById(int id);
    int getNextId();
}
