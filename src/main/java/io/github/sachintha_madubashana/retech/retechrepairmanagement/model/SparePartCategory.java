package io.github.sachintha_madubashana.retech.retechrepairmanagement.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class SparePartCategory {
    private Integer id;
    private String name;

    @Override
    public String toString() {
        return name;
    }
}
