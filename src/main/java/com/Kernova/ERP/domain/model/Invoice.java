package com.Kernova.ERP.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Invoice {
    private Long idInvoice;
    private Long clientId;
    private Long contractId;
    private Long adminId;
    private String reference;
    private BigDecimal amount;
    private BigDecimal tax;
    private BigDecimal total;
    private String paymentStatus; // Pending, Paid, Late
    private LocalDate issueDate;
    private LocalDate dueDate;

    public Invoice() {}

    public Invoice(Long idInvoice, Long clientId, Long contractId, Long adminId, String reference, BigDecimal amount, BigDecimal tax, BigDecimal total, String paymentStatus, LocalDate issueDate, LocalDate dueDate) {
        this.idInvoice = idInvoice;
        this.clientId = clientId;
        this.contractId = contractId;
        this.adminId = adminId;
        this.reference = reference;
        this.amount = amount;
        this.tax = tax;
        this.total = total;
        this.paymentStatus = paymentStatus;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
    }

    public Long getIdInvoice() { return idInvoice; }
    public void setIdInvoice(Long idInvoice) { this.idInvoice = idInvoice; }

    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }

    public Long getContractId() { return contractId; }
    public void setContractId(Long contractId) { this.contractId = contractId; }

    public Long getAdminId() { return adminId; }
    public void setAdminId(Long adminId) { this.adminId = adminId; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public BigDecimal getTax() { return tax; }
    public void setTax(BigDecimal tax) { this.tax = tax; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
}
