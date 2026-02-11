package com.mygroup.invoicemanagementsystem.repositories;

import com.mygroup.invoicemanagementsystem.entities.InvoiceDetailEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DetailRepository extends JpaRepository<InvoiceDetailEntity, Long> {
}
