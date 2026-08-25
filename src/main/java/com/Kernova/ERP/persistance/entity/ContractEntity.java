package com.Kernova.ERP.persistance.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "contracts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContractEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_contract")
    private Long idContract;

    @Column(name = "client_id")
    private Long clientId;

    @Column(name = "quote_id")
    private Long quoteId;

    @Column(name = "admin_id")
    private Long adminId;

    @Column(name = "reference", length = 30, unique = true)
    private String reference;

    @Column(name = "title", length = 150)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "contract_type", length = 100)
    private String contractType;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "amount", precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "currency", length = 10)
    private String currency;

    @Column(name = "status", length = 30)
    private String status;

    @Column(name = "signed_date")
    private LocalDate signedDate;

    @Column(name = "signed_by", length = 150)
    private String signedBy;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
