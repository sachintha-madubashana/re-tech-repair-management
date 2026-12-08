package io.github.sachintha_madubashana.retech.retechrepairmanagement.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class SpareParts {
    private Integer id;
    private String name;
    private SparePartCategory category;
    private String compatibleDevices;
    private BigDecimal unitPrice;
    private Integer stockQuantity;
    private Integer reorderLevel;

    @Override
    public String toString() {
        return name;
    }
}
