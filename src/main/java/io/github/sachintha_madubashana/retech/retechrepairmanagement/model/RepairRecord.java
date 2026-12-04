package io.github.sachintha_madubashana.retech.retechrepairmanagement.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class RepairRecord {
    String repairCode;
    String repairStatus;

    String customerName;
    String customerContact;

    String technician;

    String device;
    String faultDescription;
}
