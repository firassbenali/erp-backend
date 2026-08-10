package com.Kernova.ERP.persistance.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "invoices")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvoiceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_invoice")
    private Long idInvoice;

    @Column(name = "client_id")
    private Long clientId;

    @Column(name = "contract_id")
    private Long contractId;

    @Column(name = "admin_id")
    private Long adminId;

    @Column(name = "reference", length = 30)
    private String reference;

    @Column(name = "amount", precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "tax", precision = 19, scale = 2)
    private BigDecimal tax;

    @Column(name = "total", precision = 19, scale = 2)
    private BigDecimal total;

    @Column(name = "payment_status", length = 30)
    private String paymentStatus;

    @Column(name = "issue_date")
    private LocalDate issueDate;

    @Column(name = "due_date")
    private LocalDate dueDate;
}
