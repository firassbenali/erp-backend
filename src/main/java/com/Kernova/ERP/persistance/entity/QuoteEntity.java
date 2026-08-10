package com.Kernova.ERP.persistance.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "quotes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuoteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_quote")
    private Long idQuote;

    @Column(name = "client_id")
    private Long clientId;

    @Column(name = "admin_id")
    private Long adminId;

    @Column(name = "reference", length = 30, unique = true)
    private String reference;

    @Column(name = "title", length = 200)
    private String title;

    @Column(name = "amount", precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "tax", precision = 19, scale = 2)
    private BigDecimal tax;

    @Column(name = "discount", precision = 19, scale = 2)
    private BigDecimal discount;

    @Column(name = "total", precision = 19, scale = 2)
    private BigDecimal total;

    @Column(name = "issue_date")
    private LocalDate issueDate;

    @Column(name = "expiration_date")
    private LocalDate expirationDate;

    @Column(name = "status", length = 30)
    private String status;
}
