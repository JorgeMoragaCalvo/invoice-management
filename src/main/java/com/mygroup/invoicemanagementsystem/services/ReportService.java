package com.mygroup.invoicemanagementsystem.services;

import com.mygroup.invoicemanagementsystem.dtos.PaymentStatusSummaryDTO;
import com.mygroup.invoicemanagementsystem.entities.InvoiceEntity;
import com.mygroup.invoicemanagementsystem.repositories.InvoiceRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReportService {

    private final InvoiceRepository invoiceRepository;

    public ReportService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    public List<InvoiceEntity> getOverdueReport() {
        LocalDate thresholdDate = LocalDate.now().minusDays(30);
        return invoiceRepository.findOverdueReport(thresholdDate);
    }

    /**
     * Returns payment status summaries with counts and percentages
     */
    public List<PaymentStatusSummaryDTO> getPaymentStatusSummary() {
        List<Object[]> results = invoiceRepository.findPaymentStatusSummary();
        List<PaymentStatusSummaryDTO> summaries = new ArrayList<>();
        for (Object[] row : results) {
            String status = (String) row[0];
            Long count = ((Number) row[1]).longValue();
            Double percentage = ((Number) row[2]).doubleValue();
            summaries.add(new PaymentStatusSummaryDTO(status, count, percentage));
        }
        return summaries;
    }

    public List<InvoiceEntity> getInconsistentReport() {
        return invoiceRepository.findInconsistent();
    }
}