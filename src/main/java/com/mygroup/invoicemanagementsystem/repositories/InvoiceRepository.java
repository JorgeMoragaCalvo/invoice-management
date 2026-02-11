package com.mygroup.invoicemanagementsystem.repositories;

import com.mygroup.invoicemanagementsystem.entities.InvoiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface InvoiceRepository extends JpaRepository<InvoiceEntity, Integer> {

    @Query("select i from InvoiceEntity i where i.number = :number and i.consistent = true")
    InvoiceEntity findByNumber(@Param("number") Integer number);

    @Query("select i from InvoiceEntity i where i.status = :status and i.consistent = true")
    List<InvoiceEntity> findByStatus(@Param("status") String status);

    @Query("select i from InvoiceEntity i where i.paymentStatus = :paymentStatus and i.consistent = true")
    List<InvoiceEntity> findByPaymentStatus(@Param("paymentStatus") String paymentStatus);

    @Query("select i from InvoiceEntity i where i.consistent = true")
    List<InvoiceEntity> findAllConsistent();

    // Reporting queries

    @Query("select i from InvoiceEntity i where i.consistent = true " +
           "and i.paymentDueDate < :thresholdDate " +
           "and i.payment.paymentDate is null " +
           "and i.creditNotes is empty")
    List<InvoiceEntity> findOverdueReport(@Param("thresholdDate") LocalDate thresholdDate);

    @Query("select i from InvoiceEntity i where i.consistent = false")
    List<InvoiceEntity> findInconsistent();

    @Query(value = "SELECT payment_status, invoice_count, percentage FROM v_payment_status_summary",
           nativeQuery = true)
    List<Object[]> findPaymentStatusSummary();
}
