package com.mygroup.invoicemanagementsystem.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "invoice")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceEntity {

    @Id
    private Integer number;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(nullable = false)
    private Integer totalAmount;

    @Column(nullable = false)
    private Integer daysToDue;

    @Column(nullable = false)
    private LocalDate paymentDueDate;

    @Column(nullable = false, length = 20)
    private String paymentStatus;

    @Column(nullable = false)
    private boolean consistent = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_run", nullable = false)
    private CustomerEntity customer;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InvoiceDetailEntity> details = new ArrayList<>();

    @OneToOne(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private InvoicePaymentEntity payment;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InvoiceCreditNoteEntity> creditNotes = new ArrayList<>();
}
