package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.ContractEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface JpaContractRepository extends JpaRepository<ContractEntity, Long> {
    List<ContractEntity> findByClientId(Long clientId);
    Optional<ContractEntity> findByReference(String reference);
}
