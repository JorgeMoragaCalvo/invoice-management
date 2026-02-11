package com.mygroup.invoicemanagementsystem.repositories;

import com.mygroup.invoicemanagementsystem.entities.InvoiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InvoiceRepository extends JpaRepository<InvoiceEntity, Integer> {
}
