package io.github.sachintha_madubashana.retech.retechrepairmanagement.repository;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.SparePartCategory;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.SpareParts;

import java.util.List;
import java.util.Optional;

public interface SparePartRepository {
    Optional<SpareParts> findById(int id);
    List<SpareParts> find(List<String> terms, SparePartCategory category, int page, int pageSize);
    long count(SparePartCategory category);
    long count(List<String> terms, SparePartCategory category);
    boolean save(SpareParts sparePart);
    boolean update(SpareParts sparePart);
    boolean deleteById(int id);
    int getNextId();
    List<SpareParts> findLowStockSpareParts();
}