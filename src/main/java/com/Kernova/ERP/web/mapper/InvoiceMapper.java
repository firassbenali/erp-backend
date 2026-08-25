package com.Kernova.ERP.web.mapper;

import com.Kernova.ERP.domain.model.Invoice;
import com.Kernova.ERP.web.dto.InvoiceDto;
import org.springframework.stereotype.Component;

@Component
public class InvoiceMapper {

    public InvoiceDto toDto(Invoice domain) {
        if (domain == null) return null;
        return InvoiceDto.builder()
                .idInvoice(domain.getIdInvoice())
                .clientId(domain.getClientId())
                .contractId(domain.getContractId())
                .adminId(domain.getAdminId())
                .reference(domain.getReference())
                .amount(domain.getAmount())
                .tax(domain.getTax())
                .total(domain.getTotal())
                .paymentStatus(domain.getPaymentStatus())
                .issueDate(domain.getIssueDate())
                .dueDate(domain.getDueDate())
                .build();
    }

    public Invoice toDomain(InvoiceDto dto) {
        if (dto == null) return null;
        return new Invoice(
                dto.getIdInvoice(),
                dto.getClientId(),
                dto.getContractId(),
                dto.getAdminId(),
                dto.getReference(),
                dto.getAmount(),
                dto.getTax(),
                dto.getTotal(),
                dto.getPaymentStatus(),
                dto.getIssueDate(),
                dto.getDueDate()
        );
    }
}
