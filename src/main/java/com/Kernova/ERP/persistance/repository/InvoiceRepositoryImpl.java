package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.Invoice;
import com.Kernova.ERP.domain.repository.InvoiceRepository;
import com.Kernova.ERP.persistance.entity.InvoiceEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class InvoiceRepositoryImpl implements InvoiceRepository {

    private final JpaInvoiceRepository jpaInvoiceRepository;

    public InvoiceRepositoryImpl(JpaInvoiceRepository jpaInvoiceRepository) {
        this.jpaInvoiceRepository = jpaInvoiceRepository;
    }

    @Override
    public Invoice save(Invoice invoice) {
        InvoiceEntity entity = toEntity(invoice);
        InvoiceEntity saved = jpaInvoiceRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<Invoice> findAll() {
        return jpaInvoiceRepository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public Invoice findById(Long id) {
        return jpaInvoiceRepository.findById(id).map(this::toDomain).orElse(null);
    }

    @Override
    public List<Invoice> findByClientId(Long clientId) {
        return jpaInvoiceRepository.findByClientId(clientId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Invoice> findByContractId(Long contractId) {
        return jpaInvoiceRepository.findByContractId(contractId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        jpaInvoiceRepository.deleteById(id);
    }

    private InvoiceEntity toEntity(Invoice domain) {
        if (domain == null) return null;
        return InvoiceEntity.builder()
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

    private Invoice toDomain(InvoiceEntity entity) {
        if (entity == null) return null;
        return new Invoice(
                entity.getIdInvoice(),
                entity.getClientId(),
                entity.getContractId(),
                entity.getAdminId(),
                entity.getReference(),
                entity.getAmount(),
                entity.getTax(),
                entity.getTotal(),
                entity.getPaymentStatus(),
                entity.getIssueDate(),
                entity.getDueDate()
        );
    }
}
