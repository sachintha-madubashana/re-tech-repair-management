package io.github.sachintha_madubashana.retech.retechrepairmanagement.repository;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.SparePartCategory;

import java.util.List;
import java.util.Optional;

public interface SparePartCategoryRepository {
    List<SparePartCategory> findAll();
    Optional<SparePartCategory> findById(int id);
}