package com.Kernova.ERP.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Quote {
    private Long idQuote;
    private Long clientId;
    private Long adminId;
    private String reference;
    private String title;
    private BigDecimal amount;
    private BigDecimal tax;
    private BigDecimal discount;
    private BigDecimal total;
    private LocalDate issueDate;
    private LocalDate expirationDate;
    private String status; // Draft, Sent, Accepted, Rejected

    public Quote() {}

    public Quote(Long idQuote, Long clientId, Long adminId, String reference, String title, BigDecimal amount, BigDecimal tax, BigDecimal discount, BigDecimal total, LocalDate issueDate, LocalDate expirationDate, String status) {
        this.idQuote = idQuote;
        this.clientId = clientId;
        this.adminId = adminId;
        this.reference = reference;
        this.title = title;
        this.amount = amount;
        this.tax = tax;
        this.discount = discount;
        this.total = total;
        this.issueDate = issueDate;
        this.expirationDate = expirationDate;
        this.status = status;
    }

    public Long getIdQuote() { return idQuote; }
    public void setIdQuote(Long idQuote) { this.idQuote = idQuote; }

    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }

    public Long getAdminId() { return adminId; }
    public void setAdminId(Long adminId) { this.adminId = adminId; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public BigDecimal getTax() { return tax; }
    public void setTax(BigDecimal tax) { this.tax = tax; }

    public BigDecimal getDiscount() { return discount; }
    public void setDiscount(BigDecimal discount) { this.discount = discount; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }

    public LocalDate getExpirationDate() { return expirationDate; }
    public void setExpirationDate(LocalDate expirationDate) { this.expirationDate = expirationDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
