package io.github.sachintha_madubashana.retech.retechrepairmanagement.repository;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairRecord;

import java.util.List;
import java.util.Optional;

public interface RepairRepository {
    Optional<RepairRecord> findById(int id);
    boolean existsById(int id);
    List<RepairRecord> find(List<String> terms, int page, int pageSize);
    long count(List<String> terms);
    boolean save(RepairRecord repairRecord);
    boolean update(RepairRecord repairRecord);
    boolean deleteById(int id);
    int getNextId();
}
