package com.mygroup.invoicemanagementsystem.repositories;

import com.mygroup.invoicemanagementsystem.entities.InvoicePaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentRepository extends JpaRepository<InvoicePaymentEntity, Long> {
}
