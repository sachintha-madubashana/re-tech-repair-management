package io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "repair_status")
@NoArgsConstructor
@Getter
@Setter
public class RepairStatusEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "status", length = 30, nullable = false)
    private String status;
}
