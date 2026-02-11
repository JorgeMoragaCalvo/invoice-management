package com.mygroup.invoicemanagementsystem.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class InvoiceFileDTO {

    @JsonProperty("invoices")
    private List<InvoiceDTO> invoices;
}