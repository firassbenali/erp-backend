package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.Contract;
import java.util.List;

public interface ContractRepository {
    Contract save(Contract contract);
    List<Contract> findAll();
    Contract findById(Long id);
    List<Contract> findByClientId(Long clientId);
    Contract findByReference(String reference);
    void deleteById(Long id);
}
