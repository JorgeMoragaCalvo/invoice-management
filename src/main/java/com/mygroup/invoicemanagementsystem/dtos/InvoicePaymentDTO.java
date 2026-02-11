package com.mygroup.invoicemanagementsystem.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvoicePaymentDTO {

    @JsonProperty("payment_method")
    private String paymentMethod;

    @JsonProperty("payment_date")
    private String paymentDate;
}