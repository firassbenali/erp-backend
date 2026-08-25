package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.Contract;
import com.Kernova.ERP.domain.repository.ContractRepository;
import com.Kernova.ERP.persistance.entity.ContractEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ContractRepositoryImpl implements ContractRepository {

    private final JpaContractRepository jpaContractRepository;

    public ContractRepositoryImpl(JpaContractRepository jpaContractRepository) {
        this.jpaContractRepository = jpaContractRepository;
    }

    @Override
    public Contract save(Contract contract) {
        ContractEntity entity = toEntity(contract);
        ContractEntity saved = jpaContractRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<Contract> findAll() {
        return jpaContractRepository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public Contract findById(Long id) {
        return jpaContractRepository.findById(id).map(this::toDomain).orElse(null);
    }

    @Override
    public List<Contract> findByClientId(Long clientId) {
        return jpaContractRepository.findByClientId(clientId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public Contract findByReference(String reference) {
        return jpaContractRepository.findByReference(reference).map(this::toDomain).orElse(null);
    }

    @Override
    public void deleteById(Long id) {
        jpaContractRepository.deleteById(id);
    }

    private ContractEntity toEntity(Contract domain) {
        if (domain == null) return null;
        return ContractEntity.builder()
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

    private Contract toDomain(ContractEntity entity) {
        if (entity == null) return null;
        return new Contract(
                entity.getIdContract(),
                entity.getClientId(),
                entity.getQuoteId(),
                entity.getAdminId(),
                entity.getReference(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getContractType(),
                entity.getStartDate(),
                entity.getEndDate(),
                entity.getAmount(),
                entity.getCurrency(),
                entity.getStatus(),
                entity.getSignedDate(),
                entity.getSignedBy(),
                entity.getCreatedAt()
        );
    }
}
