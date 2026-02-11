package com.mygroup.invoicemanagementsystem.controllers;

import com.mygroup.invoicemanagementsystem.dtos.LoadResultDTO;
import com.mygroup.invoicemanagementsystem.entities.InvoiceEntity;
import com.mygroup.invoicemanagementsystem.services.InvoiceLoadService;
import com.mygroup.invoicemanagementsystem.services.InvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/invoices")
@Tag(name = "Invoices", description = "Invoice management APIs")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final InvoiceLoadService invoiceLoadService;

    public InvoiceController(InvoiceService invoiceService, InvoiceLoadService invoiceLoadService) {
        this.invoiceService = invoiceService;
        this.invoiceLoadService = invoiceLoadService;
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
}