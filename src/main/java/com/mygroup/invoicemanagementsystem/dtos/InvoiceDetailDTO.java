package com.mygroup.invoicemanagementsystem.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvoiceDetailDTO {

    @JsonProperty("product_name")
    private String productName;

    @JsonProperty("unit_price")
    private Integer unitPrice;

    @JsonProperty("quantity")
    private Integer quantity;

    @JsonProperty("subtotal")
    private Integer subtotal;
}