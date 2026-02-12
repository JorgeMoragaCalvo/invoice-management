package com.mygroup.invoicemanagementsystem.services;

import com.mygroup.invoicemanagementsystem.dtos.CreditNoteCreateDTO;
import com.mygroup.invoicemanagementsystem.entities.InvoiceCreditNoteEntity;
import com.mygroup.invoicemanagementsystem.entities.InvoiceEntity;
import com.mygroup.invoicemanagementsystem.repositories.CreditNoteRepository;
import com.mygroup.invoicemanagementsystem.repositories.InvoiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class CreditNoteService {

    private final CreditNoteRepository creditNoteRepository;
    private final InvoiceRepository invoiceRepository;

    public CreditNoteService(CreditNoteRepository creditNoteRepository,
                             InvoiceRepository invoiceRepository) {
        this.creditNoteRepository = creditNoteRepository;
        this.invoiceRepository = invoiceRepository;
    }

    /**
     * Adds credit note; updates invoice status transactionally
     */
    @Transactional
    public InvoiceCreditNoteEntity addCreditNote(Integer invoiceNumber, CreditNoteCreateDTO dto) {
        InvoiceEntity invoice = invoiceRepository.findByNumber(invoiceNumber);
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice not found: " + invoiceNumber);
        }

        if (dto.getAmount() == null || dto.getAmount() <= 0) {
            throw new IllegalArgumentException("Credit note amount must be positive");
        }

        Integer existingCreditSum = creditNoteRepository.sumAmountByInvoiceNumber(invoiceNumber);
        int outstandingBalance = invoice.getTotalAmount() - existingCreditSum;

        if (dto.getAmount() > outstandingBalance) {
            throw new IllegalArgumentException(
                    "Credit note amount (" + dto.getAmount() + ") exceeds outstanding balance (" + outstandingBalance + ")");
        }

        Integer newNumber = creditNoteRepository.findMaxNumber() + 1;

        InvoiceCreditNoteEntity creditNote = new InvoiceCreditNoteEntity();
        creditNote.setNumber(newNumber);
        creditNote.setDate(LocalDate.now());
        creditNote.setAmount(dto.getAmount());
        creditNote.setInvoice(invoice);
        creditNoteRepository.save(creditNote);

        // Recalculate invoice status
        int newTotalCredit = existingCreditSum + dto.getAmount();
        if (newTotalCredit >= invoice.getTotalAmount()) {
            invoice.setStatus("Cancelled");
        } else {
            invoice.setStatus("Partial");
        }
        invoiceRepository.save(invoice);

        return creditNote;
    }
}