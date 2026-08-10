package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.InvoiceEntity;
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

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.properties")
@DisplayName("JpaInvoiceRepository — Integration Tests (PostgreSQL)")
class JpaInvoiceRepositoryIntegrationTest {

    @Autowired
    private JpaInvoiceRepository invoiceRepository;

    private InvoiceEntity savedInvoice;

    @BeforeEach
    void setUp() {
        InvoiceEntity entity = InvoiceEntity.builder()
                .clientId(10L)
                .contractId(5L)
                .adminId(1L)
                .reference("FAC-TEST-001")
                .amount(new BigDecimal("3000.00"))
                .tax(new BigDecimal("570.00"))
                .total(new BigDecimal("3570.00"))
                .paymentStatus("Pending")
                .issueDate(LocalDate.now())
                .dueDate(LocalDate.now().plusDays(30))
                .build();
        savedInvoice = invoiceRepository.save(entity);
    }

    @AfterEach
    void tearDown() {
        invoiceRepository.deleteAll();
    }

    @Test
    @DisplayName("save & findById — doit persister la facture")
    void saveAndFindById_shouldPersistInvoice() {
        assertThat(savedInvoice.getIdInvoice()).isNotNull().isPositive();
        assertThat(invoiceRepository.findById(savedInvoice.getIdInvoice())).isPresent();
    }

    @Test
    @DisplayName("findByClientId — doit filtrer les factures par clientId")
    void findByClientId_shouldReturnInvoices() {
        List<InvoiceEntity> invoices = invoiceRepository.findByClientId(10L);
        assertThat(invoices).hasSize(1);
        assertThat(invoices.get(0).getReference()).isEqualTo("FAC-TEST-001");
    }

    @Test
    @DisplayName("findByContractId — doit filtrer les factures par contractId")
    void findByContractId_shouldReturnInvoices() {
        List<InvoiceEntity> invoices = invoiceRepository.findByContractId(5L);
        assertThat(invoices).hasSize(1);
    }
}
