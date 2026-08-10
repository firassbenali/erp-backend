package com.Kernova.ERP.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractDto {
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
    private String status;
    private LocalDate signedDate;
    private String signedBy;
    private LocalDateTime createdAt;
}
