package com.mygroup.invoicemanagementsystem.dtos;

import com.mygroup.invoicemanagementsystem.entities.InvoiceEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
public class InvoiceSummaryDTO {
    private Integer number;
    private LocalDate date;
    private String status;
    private Integer totalAmount;
    private Integer daysToDue;
    private LocalDate paymentDueDate;
    private String paymentStatus;

    public static InvoiceSummaryDTO fromEntity(InvoiceEntity entity) {
        return new InvoiceSummaryDTO(
                entity.getNumber(),
                entity.getDate(),
                entity.getStatus(),
                entity.getTotalAmount(),
                entity.getDaysToDue(),
                entity.getPaymentDueDate(),
                entity.getPaymentStatus()
        );
    }
}