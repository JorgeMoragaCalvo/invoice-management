package com.mygroup.invoicemanagementsystem.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mygroup.invoicemanagementsystem.dtos.*;
import com.mygroup.invoicemanagementsystem.entities.*;
import com.mygroup.invoicemanagementsystem.repositories.CustomerRepository;
import com.mygroup.invoicemanagementsystem.repositories.InvoiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class InvoiceLoadService {

    private final InvoiceRepository invoiceRepository;
    private final CustomerRepository customerRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public InvoiceLoadService(InvoiceRepository invoiceRepository,
                              CustomerRepository customerRepository) {
        this.invoiceRepository = invoiceRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public LoadResultDTO loadFromFile(InputStream inputStream) throws IOException {
        InvoiceFileDTO fileDTO = objectMapper.readValue(inputStream, InvoiceFileDTO.class);

        int totalProcessed = 0;
        int loaded = 0;
        int duplicatesSkipped = 0;
        int inconsistentCount = 0;

        // Persists invoices, skipping duplicates; tracks consistency and status
        for (InvoiceDTO dto : fileDTO.getInvoices()) {
            totalProcessed++;

            // Skip duplicates already in DB
            if (invoiceRepository.existsById(dto.getInvoiceNumber())) {
                duplicatesSkipped++;
                continue;
            }

            // Map customer (save or reuse existing)
            CustomerEntity customer = mapCustomer(dto.getCustomer());

            // Create an invoice entity
            InvoiceEntity invoice = new InvoiceEntity();
            invoice.setNumber(dto.getInvoiceNumber());
            invoice.setDate(LocalDate.parse(dto.getInvoiceDate()));
            invoice.setTotalAmount(dto.getTotalAmount());
            invoice.setDaysToDue(dto.getDaysToDue());
            invoice.setPaymentDueDate(LocalDate.parse(dto.getPaymentDueDate()));
            invoice.setCustomer(customer);

            // Consistency check: sum of detail subtotals vs. total_amount
            boolean isConsistent = checkConsistency(dto);
            invoice.setConsistent(isConsistent);
            if (!isConsistent) {
                inconsistentCount++;
            }

            // Calculate invoice status from credit notes
            String calculatedStatus = calculateInvoiceStatus(dto);
            invoice.setStatus(calculatedStatus);

            // Calculate payment status
            String calculatedPaymentStatus = calculatePaymentStatus(dto);
            invoice.setPaymentStatus(calculatedPaymentStatus);

            // Map details
            List<InvoiceDetailEntity> details = mapDetails(dto.getInvoiceDetail(), invoice);
            invoice.setDetails(details);

            // Map payment
            InvoicePaymentEntity payment = mapPayment(dto.getInvoicePayment(), invoice);
            invoice.setPayment(payment);

            // Map credit notes
            List<InvoiceCreditNoteEntity> creditNotes = mapCreditNotes(dto.getInvoiceCreditNote(), invoice);
            invoice.setCreditNotes(creditNotes);

            invoiceRepository.save(invoice);
            loaded++;
        }

        return new LoadResultDTO(totalProcessed, loaded, duplicatesSkipped, inconsistentCount);
    }

    private CustomerEntity mapCustomer(CustomerDTO dto) {
        // Maps or persists customer based on existence
        return customerRepository.findById(dto.getCustomerRun())
                .orElseGet(() -> {
                    CustomerEntity customer = new CustomerEntity();
                    customer.setRun(dto.getCustomerRun());
                    customer.setName(dto.getCustomerName());
                    customer.setEmail(dto.getCustomerEmail());
                    return customerRepository.save(customer);
                });
    }

    /**
     * Validates invoice consistency by comparing a subtotals sum
     */
    private boolean checkConsistency(InvoiceDTO dto) {
        int sumSubtotals = 0;
        if (dto.getInvoiceDetail() != null) {
            for (InvoiceDetailDTO detail : dto.getInvoiceDetail()) {
                sumSubtotals += detail.getSubtotal();
            }
        }
        return sumSubtotals == dto.getTotalAmount();
    }

    /**
     * Determines invoice status based on credit notes
     */
    private String calculateInvoiceStatus(InvoiceDTO dto) {
        List<InvoiceCreditNoteDTO> creditNotes = dto.getInvoiceCreditNote();
        if (creditNotes == null || creditNotes.isEmpty()) {
            return "Issued";
        }

        int totalCreditNoteAmount = 0;
        for (InvoiceCreditNoteDTO cn : creditNotes) {
            totalCreditNoteAmount += cn.getCreditNoteAmount();
        }

        if (totalCreditNoteAmount >= dto.getTotalAmount()) {
            return "Cancelled";
        }
        return "Partial";
    }

    private String calculatePaymentStatus(InvoiceDTO dto) {
        // If the payment date exists → Paid
        if (dto.getInvoicePayment() != null && dto.getInvoicePayment().getPaymentDate() != null) {
            return "Paid";
        }

        // If payment_due_date is before today → Overdue
        LocalDate dueDate = LocalDate.parse(dto.getPaymentDueDate());
        if (dueDate.isBefore(LocalDate.now())) {
            return "Overdue";
        }

        return "Pending";
    }

    private List<InvoiceDetailEntity> mapDetails(List<InvoiceDetailDTO> dtos, InvoiceEntity invoice) {
        List<InvoiceDetailEntity> entities = new ArrayList<>();
        if (dtos != null) {
            // Maps DTOs to invoice detail entities
            for (InvoiceDetailDTO dto : dtos) {
                InvoiceDetailEntity entity = new InvoiceDetailEntity();
                entity.setProductName(dto.getProductName());
                entity.setUnitPrice(dto.getUnitPrice());
                entity.setQuantity(dto.getQuantity());
                entity.setSubTotal(dto.getSubtotal());
                entity.setInvoice(invoice);
                entities.add(entity);
            }
        }
        return entities;
    }

    private InvoicePaymentEntity mapPayment(InvoicePaymentDTO dto, InvoiceEntity invoice) {
        InvoicePaymentEntity entity = new InvoicePaymentEntity();
        // Sets payment date and method if input exists
        if (dto != null) {
            entity.setPaymentMethod(dto.getPaymentMethod());
            if (dto.getPaymentDate() != null) {
                entity.setPaymentDate(LocalDate.parse(dto.getPaymentDate()));
            }
        }
        entity.setInvoice(invoice);
        return entity;
    }

    private List<InvoiceCreditNoteEntity> mapCreditNotes(List<InvoiceCreditNoteDTO> dtos, InvoiceEntity invoice) {
        List<InvoiceCreditNoteEntity> entities = new ArrayList<>();
        if (dtos != null) {
            // Maps credit note DTOs to entities; associates with invoice
            for (InvoiceCreditNoteDTO dto : dtos) {
                InvoiceCreditNoteEntity entity = new InvoiceCreditNoteEntity();
                entity.setNumber(dto.getCreditNoteNumber());
                entity.setDate(LocalDate.parse(dto.getCreditNoteDate()));
                entity.setAmount(dto.getCreditNoteAmount());
                entity.setInvoice(invoice);
                entities.add(entity);
            }
        }
        return entities;
    }
}