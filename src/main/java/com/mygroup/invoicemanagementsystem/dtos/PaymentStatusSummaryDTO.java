package com.mygroup.invoicemanagementsystem.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class PaymentStatusSummaryDTO {
    private String paymentStatus;
    private Long count;
    private Double percentage;
}