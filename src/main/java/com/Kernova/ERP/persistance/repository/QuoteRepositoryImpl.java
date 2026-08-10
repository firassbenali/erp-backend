package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.Quote;
import com.Kernova.ERP.domain.repository.QuoteRepository;
import com.Kernova.ERP.persistance.entity.QuoteEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class QuoteRepositoryImpl implements QuoteRepository {

    private final JpaQuoteRepository jpaQuoteRepository;

    public QuoteRepositoryImpl(JpaQuoteRepository jpaQuoteRepository) {
        this.jpaQuoteRepository = jpaQuoteRepository;
    }

    @Override
    public Quote save(Quote quote) {
        QuoteEntity entity = toEntity(quote);
        QuoteEntity saved = jpaQuoteRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<Quote> findAll() {
        return jpaQuoteRepository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public Quote findById(Long id) {
        return jpaQuoteRepository.findById(id).map(this::toDomain).orElse(null);
    }

    @Override
    public List<Quote> findByClientId(Long clientId) {
        return jpaQuoteRepository.findByClientId(clientId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public Quote findByReference(String reference) {
        return jpaQuoteRepository.findByReference(reference).map(this::toDomain).orElse(null);
    }

    @Override
    public void deleteById(Long id) {
        jpaQuoteRepository.deleteById(id);
    }

    private QuoteEntity toEntity(Quote domain) {
        if (domain == null) return null;
        return QuoteEntity.builder()
                .idQuote(domain.getIdQuote())
                .clientId(domain.getClientId())
                .adminId(domain.getAdminId())
                .reference(domain.getReference())
                .title(domain.getTitle())
                .amount(domain.getAmount())
                .tax(domain.getTax())
                .discount(domain.getDiscount())
                .total(domain.getTotal())
                .issueDate(domain.getIssueDate())
                .expirationDate(domain.getExpirationDate())
                .status(domain.getStatus())
                .build();
    }

    private Quote toDomain(QuoteEntity entity) {
        if (entity == null) return null;
        return new Quote(
                entity.getIdQuote(),
                entity.getClientId(),
                entity.getAdminId(),
                entity.getReference(),
                entity.getTitle(),
                entity.getAmount(),
                entity.getTax(),
                entity.getDiscount(),
                entity.getTotal(),
                entity.getIssueDate(),
                entity.getExpirationDate(),
                entity.getStatus()
        );
    }
}
