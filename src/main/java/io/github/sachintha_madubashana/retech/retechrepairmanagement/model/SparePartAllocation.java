package io.github.sachintha_madubashana.retech.retechrepairmanagement.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class SparePartAllocation {
    private Integer id;
    private RepairRecord repairRecord;
    private SpareParts sparePart;
    private Integer quantity;
    private BigDecimal recordedUnitPrice;
    private BigDecimal lineTotalPrice;
    private LocalDateTime allocatedDate;
}
