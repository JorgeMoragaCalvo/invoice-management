package com.mygroup.invoicemanagementsystem.repositories;

import com.mygroup.invoicemanagementsystem.entities.InvoiceCreditNoteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CreditNoteRepository extends JpaRepository<InvoiceCreditNoteEntity, Integer> {

    @Query("SELECT COALESCE(MAX(cn.number), 0) FROM InvoiceCreditNoteEntity cn")
    Integer findMaxNumber();

    @Query("SELECT COALESCE(SUM(cn.amount), 0) FROM InvoiceCreditNoteEntity cn WHERE cn.invoice.number = :invoiceNumber")
    Integer sumAmountByInvoiceNumber(@Param("invoiceNumber") Integer invoiceNumber);
}
