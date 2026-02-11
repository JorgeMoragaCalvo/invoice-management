package com.mygroup.invoicemanagementsystem.controllers;

import com.mygroup.invoicemanagementsystem.dtos.PaymentStatusSummaryDTO;
import com.mygroup.invoicemanagementsystem.entities.InvoiceEntity;
import com.mygroup.invoicemanagementsystem.services.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/invoices/reports")
@Tag(name = "Reports", description = "Invoice reporting APIs")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @Operation(
            summary = "Get overdue invoices report",
            description = "Returns consistent invoices more than 30 days overdue without payment or credit notes"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Report generated successfully")
    })
    @GetMapping("/overdue")
    public ResponseEntity<List<InvoiceEntity>> getOverdueReport() {
        return new ResponseEntity<>(reportService.getOverdueReport(), HttpStatus.OK);
    }

    @Operation(
            summary = "Get payment status summary",
            description = "Returns count and percentage of invoices grouped by payment status (Paid, Pending, Overdue)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Summary generated successfully")
    })
    @GetMapping("/payment-summary")
    public ResponseEntity<List<PaymentStatusSummaryDTO>> getPaymentStatusSummary() {
        return new ResponseEntity<>(reportService.getPaymentStatusSummary(), HttpStatus.OK);
    }

    @Operation(
            summary = "Get inconsistent invoices report",
            description = "Returns all invoices where the total amount does not match the sum of product subtotals"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Report generated successfully")
    })
    @GetMapping("/inconsistent")
    public ResponseEntity<List<InvoiceEntity>> getInconsistentReport() {
        return new ResponseEntity<>(reportService.getInconsistentReport(), HttpStatus.OK);
    }
}