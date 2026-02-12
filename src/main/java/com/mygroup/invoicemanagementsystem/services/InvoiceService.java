package com.mygroup.invoicemanagementsystem.services;

import com.mygroup.invoicemanagementsystem.dtos.InvoiceSummaryDTO;
import com.mygroup.invoicemanagementsystem.entities.InvoiceEntity;
import com.mygroup.invoicemanagementsystem.repositories.InvoiceRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class InvoiceService {

    private static final Set<String> VALID_STATUSES = Set.of("Issued", "Partial", "Cancelled");
    private static final Set<String> VALID_PAYMENT_STATUSES = Set.of("Pending", "Paid", "Overdue");

    private final InvoiceRepository invoiceRepository;

    public InvoiceService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    public InvoiceEntity createInvoice(InvoiceEntity invoiceEntity) {
        return invoiceRepository.save(invoiceEntity);
    }

    public InvoiceEntity getInvoiceByNumber(Integer number){
        if (number < 1 || number > 50) {
            throw new IllegalArgumentException("Invoice number must be between 1 and 50");
        }
        return invoiceRepository.findByNumber(number);
    }

    /**
     * Returns invoice summaries filtered by normalized status
     */
    public List<InvoiceSummaryDTO> getInvoiceByStatus(String status){
        String normalized = status.substring(0, 1).toUpperCase() + status.substring(1).toLowerCase();
        if (!VALID_STATUSES.contains(normalized)) {
            throw new IllegalArgumentException("Invalid status: " + status + ". Must be one of: " + VALID_STATUSES);
        }
        return invoiceRepository.findByStatus(normalized).stream()
                .map(InvoiceSummaryDTO::fromEntity).toList();
    }

    /**
     * Retrieves invoices by payment status after validation
     */
    public List<InvoiceSummaryDTO> getInvoiceByPayment(String payment){
        String normalized = payment.substring(0, 1).toUpperCase() + payment.substring(1).toLowerCase();
        if (!VALID_PAYMENT_STATUSES.contains(normalized)) {
            throw new IllegalArgumentException("Invalid payment status: " + payment + ". Must be one of: " + VALID_PAYMENT_STATUSES);
        }
        return invoiceRepository.findByPaymentStatus(normalized).stream()
                .map(InvoiceSummaryDTO::fromEntity).toList();
    }

    public List<InvoiceSummaryDTO> getAllInvoices(){
        return invoiceRepository.findAllConsistent().stream()
                .map(InvoiceSummaryDTO::fromEntity).toList();
    }
}
