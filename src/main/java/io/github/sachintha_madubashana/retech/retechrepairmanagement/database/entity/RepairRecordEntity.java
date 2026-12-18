package io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "repair")
@NoArgsConstructor
@Getter
@Setter
public class RepairRecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerEntity customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private UserEntity createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_type", nullable = false)
    private DeviceTypeEntity deviceType;

    @Column(name = "brand", length = 50)
    private String brand;

    @Column(name = "model", length = 50)
    private String model;

    @Column(name = "serial_number", length = 50)
    private String serialNumber;

    @Column(name = "reported_fault", columnDefinition = "TEXT")
    private String reportedFault;

    @Column(name = "diagnosis", columnDefinition = "TEXT")
    private String diagnosis;

    @Column(name = "technician_notes", columnDefinition = "TEXT")
    private String technicianNotes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "technician_id", nullable = false)
    private TechnicianEntity technician;

    @Column(name = "received_date")
    private LocalDate receivedDate;

    @Column(name = "estimated_completion_date")
    private LocalDate estimatedCompletionDate;

    @Column(name = "estimated_service_charge", precision = 10, scale = 0)
    private BigDecimal estimatedServiceCharge;

    @Column(name = "final_service_charge", precision = 10, scale = 0)
    private BigDecimal finalServiceCharge;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repair_status_id", nullable = false)
    private RepairStatusEntity repairStatus;

}
