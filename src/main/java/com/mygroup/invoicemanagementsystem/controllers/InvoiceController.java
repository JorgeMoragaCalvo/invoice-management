package com.mygroup.invoicemanagementsystem.controllers;

import com.mygroup.invoicemanagementsystem.dtos.CreditNoteCreateDTO;
import com.mygroup.invoicemanagementsystem.dtos.InvoiceSummaryDTO;
import com.mygroup.invoicemanagementsystem.dtos.LoadResultDTO;
import com.mygroup.invoicemanagementsystem.entities.InvoiceCreditNoteEntity;
import com.mygroup.invoicemanagementsystem.entities.InvoiceEntity;
import com.mygroup.invoicemanagementsystem.services.CreditNoteService;
import com.mygroup.invoicemanagementsystem.services.InvoiceLoadService;
import com.mygroup.invoicemanagementsystem.services.InvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/invoices")
@Tag(name = "Invoices", description = "Invoice management APIs")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final InvoiceLoadService invoiceLoadService;
    private final CreditNoteService creditNoteService;

    public InvoiceController(InvoiceService invoiceService,
                             InvoiceLoadService invoiceLoadService,
                             CreditNoteService creditNoteService) {
        this.invoiceService = invoiceService;
        this.invoiceLoadService = invoiceLoadService;
        this.creditNoteService = creditNoteService;
    }

    /**
     * Loads invoices from the JSON file into a database
     */
    @Operation(
            summary = "Load invoices from JSON file",
            description = "Uploads a JSON file containing invoices, validates them, and populates the database. " +
                    "Performs consistency checks, calculates invoice status and payment status automatically."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Invoices loaded successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid file or JSON parsing error"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(value = "/load", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<LoadResultDTO> loadInvoices(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        try {
            LoadResultDTO result = invoiceLoadService.loadFromFile(file.getInputStream());
            return ResponseEntity.ok(result);
        } catch (IOException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(
            summary = "Create a single invoice",
            description = "Creates a new invoice in the database"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Invoice created successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping
    public ResponseEntity<InvoiceEntity> createInvoice(@RequestBody InvoiceEntity invoiceEntity) {
        InvoiceEntity created = invoiceService.createInvoice(invoiceEntity);
        return ResponseEntity.ok(created);
    }

    @Operation(
            summary = "Get an invoice by number",
            description = "Get an invoice from database"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Return invoice successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/{number}")
    public ResponseEntity<InvoiceEntity> getInvoice(@PathVariable Integer number) {
        InvoiceEntity invoiceByNumber = invoiceService.getInvoiceByNumber(number);
        return ResponseEntity.ok(invoiceByNumber);
    }

    @Operation(
            summary = "Get an invoice by status",
            description = "Get an invoice by status from database"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Return invoice successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/status/{status}")
    public ResponseEntity<List<InvoiceSummaryDTO>> getInvoiceByStatus(
            @Parameter(description = "Invoice status", schema = @Schema(allowableValues = {"Issued", "Partial", "Cancelled"}))
            @PathVariable String status){
        List<InvoiceSummaryDTO> invoiceByStatus = invoiceService.getInvoiceByStatus(status);
        return new ResponseEntity<>(invoiceByStatus, HttpStatus.OK);
    }

    @Operation(
            summary = "Get an invoice by payment status",
            description = "Get an invoice by payment status from database"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Return invoice successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/payment/{payment}")
    public ResponseEntity<List<InvoiceSummaryDTO>> getInvoiceByPayment(
            @Parameter(description = "Payment status", schema = @Schema(allowableValues = {"Pending", "Paid", "Overdue"}))
            @PathVariable String payment){
        List<InvoiceSummaryDTO> invoiceByPayment = invoiceService.getInvoiceByPayment(payment);
        return new ResponseEntity<>(invoiceByPayment, HttpStatus.OK);
    }

    @Operation(
            summary = "Add a credit note to an invoice",
            description = "Creates a credit note for the specified invoice. The CN number is auto-generated and the date is set to today."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Credit note created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request or amount exceeds balance")
    })
    @PostMapping("/{invoiceNumber}/credit-notes")
    public ResponseEntity<InvoiceCreditNoteEntity> addCreditNote(
            @PathVariable Integer invoiceNumber,
            @RequestBody CreditNoteCreateDTO creditNoteCreateDTO) {
        InvoiceCreditNoteEntity created = creditNoteService.addCreditNote(invoiceNumber, creditNoteCreateDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/")
    public ResponseEntity<List<InvoiceSummaryDTO>> getAllInvoices(){
        List<InvoiceSummaryDTO> invoices = invoiceService.getAllInvoices();
        return new ResponseEntity<>(invoices, HttpStatus.OK);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}