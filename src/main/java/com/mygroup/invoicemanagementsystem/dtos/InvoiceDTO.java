package com.mygroup.invoicemanagementsystem.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class InvoiceDTO {

    @JsonProperty("invoice_number")
    private Integer invoiceNumber;

    @JsonProperty("invoice_date")
    private String invoiceDate;

    @JsonProperty("invoice_status")
    private String invoiceStatus;

    @JsonProperty("total_amount")
    private Integer totalAmount;

    @JsonProperty("days_to_due")
    private Integer daysToDue;

    @JsonProperty("payment_due_date")
    private String paymentDueDate;

    @JsonProperty("payment_status")
    private String paymentStatus;

    @JsonProperty("invoice_detail")
    private List<InvoiceDetailDTO> invoiceDetail;

    @JsonProperty("invoice_payment")
    private InvoicePaymentDTO invoicePayment;

    @JsonProperty("invoice_credit_note")
    private List<InvoiceCreditNoteDTO> invoiceCreditNote;

    @JsonProperty("customer")
    private CustomerDTO customer;
}