package io.github.sachintha_madubashana.retech.retechrepairmanagement.model;

public record RepairStats(
        long receivedRepairs,
        long diagnosingRepairs,
        long inProgressRepairs,
        long readyForCollectionRepairs,
        long totalRepairs
) {
}
