package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.Invoice;
import java.util.List;

public interface InvoiceRepository {
    Invoice save(Invoice invoice);
    List<Invoice> findAll();
    Invoice findById(Long id);
    List<Invoice> findByClientId(Long clientId);
    List<Invoice> findByContractId(Long contractId);
    void deleteById(Long id);
}
