package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.QuoteEntity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.properties")
@DisplayName("JpaQuoteRepository — Integration Tests (PostgreSQL)")
class JpaQuoteRepositoryIntegrationTest {

    @Autowired
    private JpaQuoteRepository quoteRepository;

    private QuoteEntity savedQuote;

    @BeforeEach
    void setUp() {
        QuoteEntity entity = QuoteEntity.builder()
                .clientId(10L)
                .adminId(1L)
                .reference("DEV-TEST-001")
                .title("Devis CRM")
                .amount(new BigDecimal("4000.00"))
                .tax(new BigDecimal("760.00"))
                .discount(new BigDecimal("200.00"))
                .total(new BigDecimal("4560.00"))
                .status("Draft")
                .issueDate(LocalDate.now())
                .expirationDate(LocalDate.now().plusDays(30))
                .build();
        savedQuote = quoteRepository.save(entity);
    }

    @AfterEach
    void tearDown() {
        quoteRepository.deleteAll();
    }

    @Test
    @DisplayName("save & findById — doit persister le devis")
    void saveAndFindById_shouldPersistQuote() {
        assertThat(savedQuote.getIdQuote()).isNotNull().isPositive();
        assertThat(quoteRepository.findById(savedQuote.getIdQuote())).isPresent();
    }

    @Test
    @DisplayName("findByReference — doit retrouver le devis par référence")
    void findByReference_shouldReturnQuote() {
        Optional<QuoteEntity> found = quoteRepository.findByReference("DEV-TEST-001");
        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("Devis CRM");
    }

    @Test
    @DisplayName("findByClientId — doit filtrer par clientId")
    void findByClientId_shouldReturnQuotes() {
        List<QuoteEntity> quotes = quoteRepository.findByClientId(10L);
        assertThat(quotes).hasSize(1);
    }
}
