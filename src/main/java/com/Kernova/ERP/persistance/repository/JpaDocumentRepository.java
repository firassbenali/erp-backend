package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.DocumentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JpaDocumentRepository extends JpaRepository<DocumentEntity, Long> {
    List<DocumentEntity> findByClientId(Long clientId);
    List<DocumentEntity> findByCategory(String category);
    List<DocumentEntity> findByClientIdAndCategory(Long clientId, String category);
}
