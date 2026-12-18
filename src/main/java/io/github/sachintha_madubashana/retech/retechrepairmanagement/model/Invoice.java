package io.github.sachintha_madubashana.retech.retechrepairmanagement.model;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.IdFormatter;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Invoice {
    private Integer id;
    private RepairRecord repairRecord;
    private User processedBy;
    private BigDecimal partsTotal;
    private BigDecimal serviceCharge;
    private BigDecimal grandTotal;
    private BigDecimal amountPaid;
    private BigDecimal balance;
    private PaymentMethod paymentMethod;
    private LocalDateTime invoiceDate;

    public String getFormattedId() {
        return IdFormatter.formatInvoice(id);
    }

}
