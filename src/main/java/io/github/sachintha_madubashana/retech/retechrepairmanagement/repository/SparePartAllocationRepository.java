package io.github.sachintha_madubashana.retech.retechrepairmanagement.repository;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.SparePartAllocation;

import java.util.List;

public interface SparePartAllocationRepository {
    boolean add(SparePartAllocation allocation);
    boolean update(SparePartAllocation allocation);
    boolean delete(int id);
    List<SparePartAllocation> findByRepairID(int repairID);
    long countByRepairID(int repairID);
}