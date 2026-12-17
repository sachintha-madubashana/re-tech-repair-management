package io.github.sachintha_madubashana.retech.retechrepairmanagement.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RepairStatus {
    private Integer id;
    private String status;

    public RepairStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return status;
    }
}
