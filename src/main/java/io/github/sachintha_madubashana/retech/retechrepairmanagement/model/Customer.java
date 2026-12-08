package io.github.sachintha_madubashana.retech.retechrepairmanagement.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Customer {
    int id;
    String name;
    String email;
    String phone;
    String address;

    @Override
    public String toString() {
        return String.format("%s - %s - %s", id, name, phone);
    }
}
