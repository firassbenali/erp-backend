package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.Quote;
import java.util.List;

public interface QuoteRepository {
    Quote save(Quote quote);
    List<Quote> findAll();
    Quote findById(Long id);
    List<Quote> findByClientId(Long clientId);
    Quote findByReference(String reference);
    void deleteById(Long id);
}
