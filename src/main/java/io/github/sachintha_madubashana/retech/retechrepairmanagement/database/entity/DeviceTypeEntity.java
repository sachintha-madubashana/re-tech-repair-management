package io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "device_type")
@NoArgsConstructor
@Getter
@Setter
public class DeviceTypeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "type", length = 50, nullable = false)
    private String type;
}
