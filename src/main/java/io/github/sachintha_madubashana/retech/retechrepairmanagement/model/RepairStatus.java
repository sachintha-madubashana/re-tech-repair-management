package io.github.sachintha_madubashana.retech.retechrepairmanagement.model;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RepairStatus {
    private Integer id;
    private String name;

    public RepairStatus(String name) {
        this.name = name;
    }
}
