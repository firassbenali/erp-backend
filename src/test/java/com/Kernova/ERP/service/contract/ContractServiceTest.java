package com.Kernova.ERP.service.contract;

import com.Kernova.ERP.domain.model.Contract;
import com.Kernova.ERP.domain.repository.ContractRepository;
import com.Kernova.ERP.service.notification.NotificationService;
import com.Kernova.ERP.service.pdf.PdfGeneratorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ContractService — Unit Tests")
class ContractServiceTest {

    @Mock
    private ContractRepository contractRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private PdfGeneratorService pdfGeneratorService;

    @InjectMocks
    private ContractService contractService;

    private Contract sampleContract;

    @BeforeEach
    void setUp() {
        sampleContract = new Contract();
        sampleContract.setIdContract(1L);
        sampleContract.setClientId(10L);
        sampleContract.setAdminId(1L);
        sampleContract.setReference("CTR-2026-001");
        sampleContract.setTitle("Contrat de Maintenance ERP");
        sampleContract.setDescription("Maintenance mensuelle");
        sampleContract.setAmount(new BigDecimal("1500.00"));
        sampleContract.setCurrency("TND");
        sampleContract.setStartDate(LocalDate.now());
        sampleContract.setEndDate(LocalDate.now().plusYears(1));
        sampleContract.setStatus("Draft");
    }

    @Test
    @DisplayName("createContract — doit auto-générer la référence et la devise par défaut si absentes")
    void createContract_shouldAutoGenerateReferenceAndDefaultCurrency() {
        when(contractRepository.save(any(Contract.class))).thenAnswer(inv -> inv.getArgument(0));

        Contract input = new Contract();
        input.setTitle("Nouveau Contrat");
        input.setClientId(10L);
        input.setAdminId(1L);

        Contract result = contractService.createContract(input);

        assertThat(result.getReference()).startsWith("CTR-").hasSize(12);
        assertThat(result.getStatus()).isEqualTo("Draft");
        assertThat(result.getCurrency()).isEqualTo("TND");
        assertThat(result.getCreatedAt()).isNotNull();

        verify(notificationService).createNotification(
                eq(1L), eq(10L), eq("Nouveau contrat créé"), anyString(), eq("CONTRACT")
        );
    }

    @Test
    @DisplayName("createContract — doit conserver la référence et les valeurs fournies")
    void createContract_shouldKeepProvidedValues() {
        sampleContract.setReference("CTR-CUSTOM01");
        sampleContract.setStatus("Active");
        sampleContract.setCurrency("EUR");

        when(contractRepository.save(any(Contract.class))).thenAnswer(inv -> inv.getArgument(0));

        Contract result = contractService.createContract(sampleContract);

        assertThat(result.getReference()).isEqualTo("CTR-CUSTOM01");
        assertThat(result.getStatus()).isEqualTo("Active");
        assertThat(result.getCurrency()).isEqualTo("EUR");
    }

    @Test
    @DisplayName("getAllContracts — doit retourner la liste complète des contrats")
    void getAllContracts_shouldReturnList() {
        when(contractRepository.findAll()).thenReturn(List.of(sampleContract));

        List<Contract> contracts = contractService.getAllContracts();

        assertThat(contracts).hasSize(1);
        assertThat(contracts.get(0).getTitle()).isEqualTo("Contrat de Maintenance ERP");
    }

    @Test
    @DisplayName("getContractsByClientId — doit filtrer par clientId")
    void getContractsByClientId_shouldFilterByClient() {
        when(contractRepository.findByClientId(10L)).thenReturn(List.of(sampleContract));

        List<Contract> contracts = contractService.getContractsByClientId(10L);

        assertThat(contracts).hasSize(1);
        assertThat(contracts.get(0).getClientId()).isEqualTo(10L);
    }

    @Test
    @DisplayName("getContractById — doit lever une exception si non trouvé")
    void getContractById_shouldThrowIfNotFound() {
        when(contractRepository.findById(99L)).thenReturn(null);

        assertThatThrownBy(() -> contractService.getContractById(99L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("updateStatus — doit modifier le statut et émettre une notification")
    void updateStatus_shouldUpdateStatusAndNotify() {
        when(contractRepository.findById(1L)).thenReturn(sampleContract);
        when(contractRepository.save(any(Contract.class))).thenAnswer(inv -> inv.getArgument(0));

        Contract updated = contractService.updateStatus(1L, "Terminated");

        assertThat(updated.getStatus()).isEqualTo("Terminated");
        verify(notificationService).createNotification(
                eq(1L), eq(10L), eq("Mise à jour du statut du contrat"), anyString(), eq("CONTRACT")
        );
    }

    @Test
    @DisplayName("signContract — doit marquer comme Active, fixer signedBy et signedDate")
    void signContract_shouldSignAndActivateContract() {
        when(contractRepository.findById(1L)).thenReturn(sampleContract);
        when(contractRepository.save(any(Contract.class))).thenAnswer(inv -> inv.getArgument(0));

        Contract signed = contractService.signContract(1L, "Directeur Client");

        assertThat(signed.getStatus()).isEqualTo("Active");
        assertThat(signed.getSignedBy()).isEqualTo("Directeur Client");
        assertThat(signed.getSignedDate()).isEqualTo(LocalDate.now());

        verify(notificationService).createNotification(
                eq(1L), eq(10L), eq("Contrat Signé"), anyString(), eq("CONTRACT")
        );
    }

    @Test
    @DisplayName("deleteContract — doit supprimer par ID si existant")
    void deleteContract_shouldDeleteIfExists() {
        when(contractRepository.findById(1L)).thenReturn(sampleContract);

        contractService.deleteContract(1L);

        verify(contractRepository).deleteById(1L);
    }

    @Test
    @DisplayName("generateContractPdf — doit générer le flux PDF")
    void generateContractPdf_shouldReturnPdfStream() {
        when(contractRepository.findById(1L)).thenReturn(sampleContract);
        ByteArrayInputStream fakePdf = new ByteArrayInputStream(new byte[]{1, 2, 3});
        when(pdfGeneratorService.generatePdfDocument(any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(fakePdf);

        ByteArrayInputStream pdf = contractService.generateContractPdf(1L);

        assertThat(pdf).isNotNull();
        verify(pdfGeneratorService).generatePdfDocument(
                any(), any(), any(), any(), any(), any(), any(), any()
        );
    }
}
