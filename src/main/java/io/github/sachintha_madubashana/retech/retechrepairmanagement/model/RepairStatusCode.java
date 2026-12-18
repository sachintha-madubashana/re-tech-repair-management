package io.github.sachintha_madubashana.retech.retechrepairmanagement.model;

public enum RepairStatusCode {
    RECEIVED("Received"),
    DIAGNOSING("Diagnosing"),
    IN_PROGRESS("In Progress"),
    READY_FOR_COLLECTION("Ready for Collection"),
    COLLECTED("Collected"),
    CANCELLED("Cancelled");

    private final String displayName;

    RepairStatusCode(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public RepairStatus toRepairStatus() {
        return new RepairStatus(displayName);
    }
}