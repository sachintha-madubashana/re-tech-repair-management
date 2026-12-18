package io.github.sachintha_madubashana.retech.retechrepairmanagement.model;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.IdFormatter;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RepairRecord {
    private Integer id;
    private Customer customer;
    private User createdBy;
    private DeviceType deviceType;
    private String brand;
    private String model;
    private String serialNumber;
    private String reportedFault;
    private String diagnosis;
    private String technicianNotes;
    private Technician technician;
    private LocalDate receivedDate;
    private LocalDate estimatedCompletionDate;
    private BigDecimal estimatedServiceCharge;
    private BigDecimal finalServiceCharge;
    private RepairStatus repairStatus;

    public String getFormattedId() {
        return IdFormatter.formatRepair(id);
    }

    @Override
    public String toString() {
        return String.format("%s — %s — %s", id, customer.getName(), brand + " " + model);
    }
}
