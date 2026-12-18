package io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "spare_part_allocation")
@NoArgsConstructor
@Getter
@Setter
public class SparePartAllocationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "repair_id")
    private RepairRecordEntity repairRecord;

    @ManyToOne
    @JoinColumn(name = "spare_part_id")
    private SparePartEntity sparePart;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "recorded_unit_price", precision = 10, scale = 2)
    private BigDecimal recordedUnitPrice;

    @Column(name = "line_total", precision = 10, scale = 2)
    private BigDecimal lineTotalPrice;

    @Column(name = "allocated_at")
    private LocalDateTime allocatedDate;
}
