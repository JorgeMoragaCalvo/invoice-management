package com.mygroup.invoicemanagementsystem.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvoiceCreditNoteDTO {

    @JsonProperty("credit_note_number")
    private Integer creditNoteNumber;

    @JsonProperty("credit_note_date")
    private String creditNoteDate;

    @JsonProperty("credit_note_amount")
    private Integer creditNoteAmount;
}