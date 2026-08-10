package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.QuoteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface JpaQuoteRepository extends JpaRepository<QuoteEntity, Long> {
    List<QuoteEntity> findByClientId(Long clientId);
    Optional<QuoteEntity> findByReference(String reference);
}
