package com.Kernova.ERP.web.mapper;

import com.Kernova.ERP.domain.model.Contract;
import com.Kernova.ERP.web.dto.ContractDto;
import org.springframework.stereotype.Component;

@Component
public class ContractMapper {

    public ContractDto toDto(Contract domain) {
        if (domain == null) return null;
        return ContractDto.builder()
                .idContract(domain.getIdContract())
                .clientId(domain.getClientId())
                .quoteId(domain.getQuoteId())
                .adminId(domain.getAdminId())
                .reference(domain.getReference())
                .title(domain.getTitle())
                .description(domain.getDescription())
                .contractType(domain.getContractType())
                .startDate(domain.getStartDate())
                .endDate(domain.getEndDate())
                .amount(domain.getAmount())
                .currency(domain.getCurrency())
                .status(domain.getStatus())
                .signedDate(domain.getSignedDate())
                .signedBy(domain.getSignedBy())
                .createdAt(domain.getCreatedAt())
                .build();
    }

    public Contract toDomain(ContractDto dto) {
        if (dto == null) return null;
        return new Contract(
                dto.getIdContract(),
                dto.getClientId(),
                dto.getQuoteId(),
                dto.getAdminId(),
                dto.getReference(),
                dto.getTitle(),
                dto.getDescription(),
                dto.getContractType(),
                dto.getStartDate(),
                dto.getEndDate(),
                dto.getAmount(),
                dto.getCurrency(),
                dto.getStatus(),
                dto.getSignedDate(),
                dto.getSignedBy(),
                dto.getCreatedAt()
        );
    }
}
