package com.Kernova.ERP.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceDto {
    private Long idInvoice;
    private Long clientId;
    private Long contractId;
    private Long adminId;
    private String reference;
    private BigDecimal amount;
    private BigDecimal tax;
    private BigDecimal total;
    private String paymentStatus;
    private LocalDate issueDate;
    private LocalDate dueDate;
}
