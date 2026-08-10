package com.Kernova.ERP.web.mapper;

import com.Kernova.ERP.domain.model.Quote;
import com.Kernova.ERP.web.dto.QuoteDto;
import org.springframework.stereotype.Component;

@Component
public class QuoteMapper {

    public QuoteDto toDto(Quote domain) {
        if (domain == null) return null;
        return QuoteDto.builder()
                .idQuote(domain.getIdQuote())
                .clientId(domain.getClientId())
                .adminId(domain.getAdminId())
                .reference(domain.getReference())
                .title(domain.getTitle())
                .amount(domain.getAmount())
                .tax(domain.getTax())
                .discount(domain.getDiscount())
                .total(domain.getTotal())
                .issueDate(domain.getIssueDate())
                .expirationDate(domain.getExpirationDate())
                .status(domain.getStatus())
                .build();
    }

    public Quote toDomain(QuoteDto dto) {
        if (dto == null) return null;
        return new Quote(
                dto.getIdQuote(),
                dto.getClientId(),
                dto.getAdminId(),
                dto.getReference(),
                dto.getTitle(),
                dto.getAmount(),
                dto.getTax(),
                dto.getDiscount(),
                dto.getTotal(),
                dto.getIssueDate(),
                dto.getExpirationDate(),
                dto.getStatus()
        );
    }
}
