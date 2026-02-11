package com.mygroup.invoicemanagementsystem.services;

import com.mygroup.invoicemanagementsystem.entities.InvoiceEntity;
import com.mygroup.invoicemanagementsystem.repositories.InvoiceRepository;
import org.springframework.stereotype.Service;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;

    public InvoiceService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    public InvoiceEntity createInvoice(InvoiceEntity invoiceEntity) {
        return invoiceRepository.save(invoiceEntity);

    }
}
