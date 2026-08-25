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
public class QuoteDto {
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
    private String status;
}
