package com.Kernova.ERP.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Contract {
    private Long idContract;
    private Long clientId;
    private Long quoteId;
    private Long adminId;
    private String reference;
    private String title;
    private String description;
    private String contractType;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal amount;
    private String currency;
    private String status; // Draft, Pending Signature, Active, Expired, Cancelled
    private LocalDate signedDate;
    private String signedBy;
    private LocalDateTime createdAt;

    public Contract() {}

    public Contract(Long idContract, Long clientId, Long quoteId, Long adminId, String reference, String title, String description, String contractType, LocalDate startDate, LocalDate endDate, BigDecimal amount, String currency, String status, LocalDate signedDate, String signedBy, LocalDateTime createdAt) {
        this.idContract = idContract;
        this.clientId = clientId;
        this.quoteId = quoteId;
        this.adminId = adminId;
        this.reference = reference;
        this.title = title;
        this.description = description;
        this.contractType = contractType;
        this.startDate = startDate;
        this.endDate = endDate;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
        this.signedDate = signedDate;
        this.signedBy = signedBy;
        this.createdAt = createdAt;
    }

    public Long getIdContract() { return idContract; }
    public void setIdContract(Long idContract) { this.idContract = idContract; }

    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }

    public Long getQuoteId() { return quoteId; }
    public void setQuoteId(Long quoteId) { this.quoteId = quoteId; }

    public Long getAdminId() { return adminId; }
    public void setAdminId(Long adminId) { this.adminId = adminId; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getContractType() { return contractType; }
    public void setContractType(String contractType) { this.contractType = contractType; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getSignedDate() { return signedDate; }
    public void setSignedDate(LocalDate signedDate) { this.signedDate = signedDate; }

    public String getSignedBy() { return signedBy; }
    public void setSignedBy(String signedBy) { this.signedBy = signedBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
