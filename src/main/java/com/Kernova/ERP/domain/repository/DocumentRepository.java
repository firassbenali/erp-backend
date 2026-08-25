package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.Document;
import java.util.List;

public interface DocumentRepository {
    Document save(Document document);
    List<Document> findAll();
    Document findById(Long id);
    List<Document> findByClientId(Long clientId);
    List<Document> findByCategory(String category);
    List<Document> findByClientIdAndCategory(Long clientId, String category);
    void deleteById(Long id);
}
