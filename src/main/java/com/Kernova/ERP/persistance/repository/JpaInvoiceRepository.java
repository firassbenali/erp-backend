package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.InvoiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JpaInvoiceRepository extends JpaRepository<InvoiceEntity, Long> {
    List<InvoiceEntity> findByClientId(Long clientId);
    List<InvoiceEntity> findByContractId(Long contractId);
}
