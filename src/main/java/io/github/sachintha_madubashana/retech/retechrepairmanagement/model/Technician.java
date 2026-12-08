package io.github.sachintha_madubashana.retech.retechrepairmanagement.model;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Technician {
    private Integer id;
    private String name;

    @Override
    public String toString() {
        return name;
    }
}
