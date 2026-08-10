package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.ContractEntity;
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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.properties")
@DisplayName("JpaContractRepository — Integration Tests (PostgreSQL)")
class JpaContractRepositoryIntegrationTest {

    @Autowired
    private JpaContractRepository contractRepository;

    private ContractEntity savedContract;

    @BeforeEach
    void setUp() {
        ContractEntity entity = ContractEntity.builder()
                .clientId(10L)
                .adminId(1L)
                .reference("CTR-TEST-001")
                .title("Contrat de Support Tech")
                .description("Support annuel 24/7")
                .amount(new BigDecimal("12000.00"))
                .currency("TND")
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusYears(1))
                .status("Active")
                .createdAt(LocalDateTime.now())
                .build();
        savedContract = contractRepository.save(entity);
    }

    @AfterEach
    void tearDown() {
        contractRepository.deleteAll();
    }

    @Test
    @DisplayName("save & findById — doit persister le contrat")
    void saveAndFindById_shouldPersistContract() {
        assertThat(savedContract.getIdContract()).isNotNull().isPositive();
        assertThat(contractRepository.findById(savedContract.getIdContract())).isPresent();
    }

    @Test
    @DisplayName("findByReference — doit retrouver le contrat par référence unique")
    void findByReference_shouldReturnContract() {
        Optional<ContractEntity> found = contractRepository.findByReference("CTR-TEST-001");
        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("Contrat de Support Tech");
    }

    @Test
    @DisplayName("findByClientId — doit filtrer par clientId")
    void findByClientId_shouldReturnContracts() {
        List<ContractEntity> contracts = contractRepository.findByClientId(10L);
        assertThat(contracts).hasSize(1);
        assertThat(contracts.get(0).getReference()).isEqualTo("CTR-TEST-001");
    }
}
