package com.Kernova.ERP.service.invoice;

import com.Kernova.ERP.domain.model.Contract;
import com.Kernova.ERP.domain.model.Invoice;
import com.Kernova.ERP.domain.repository.ContractRepository;
import com.Kernova.ERP.domain.repository.InvoiceRepository;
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
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("InvoiceService — Unit Tests")
class InvoiceServiceTest {

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private ContractRepository contractRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private PdfGeneratorService pdfGeneratorService;

    @InjectMocks
    private InvoiceService invoiceService;

    private Invoice sampleInvoice;

    @BeforeEach
    void setUp() {
        sampleInvoice = new Invoice();
        sampleInvoice.setIdInvoice(1L);
        sampleInvoice.setClientId(10L);
        sampleInvoice.setAdminId(1L);
        sampleInvoice.setReference("FAC-2026-001");
        sampleInvoice.setAmount(new BigDecimal("1000.00"));
        sampleInvoice.setTax(new BigDecimal("190.00"));
        sampleInvoice.setTotal(new BigDecimal("1190.00"));
        sampleInvoice.setPaymentStatus("Pending");
        sampleInvoice.setIssueDate(LocalDate.now());
        sampleInvoice.setDueDate(LocalDate.now().plusDays(30));
    }

    @Test
    @DisplayName("createInvoice — doit calculer le total (Montant + TVA) et générer la référence")
    void createInvoice_shouldCalculateTotalAndGenerateReference() {
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));

        Invoice input = new Invoice();
        input.setClientId(10L);
        input.setAdminId(1L);
        input.setAmount(new BigDecimal("500.00"));
        input.setTax(new BigDecimal("95.00"));

        Invoice result = invoiceService.createInvoice(input);

        assertThat(result.getReference()).startsWith("FAC-").hasSize(12);
        assertThat(result.getPaymentStatus()).isEqualTo("Pending");
        assertThat(result.getTotal()).isEqualByComparingTo("595.00");
        assertThat(result.getDueDate()).isEqualTo(result.getIssueDate().plusDays(30));

        verify(notificationService).createNotification(
                eq(1L), eq(10L), eq("Nouvelle Facture Créée"), anyString(), eq("INVOICE")
        );
    }

    @Test
    @DisplayName("createInvoiceFromContract — doit générer la facture avec calcul de TVA basé sur le contrat")
    void createInvoiceFromContract_shouldCreateInvoiceFromContract() {
        Contract contract = new Contract();
        contract.setIdContract(5L);
        contract.setClientId(10L);
        contract.setAdminId(1L);
        contract.setReference("CTR-2026-005");
        contract.setAmount(new BigDecimal("2000.00"));

        when(contractRepository.findById(5L)).thenReturn(contract);
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));

        Invoice invoice = invoiceService.createInvoiceFromContract(5L, new BigDecimal("19.00"));

        assertThat(invoice.getClientId()).isEqualTo(10L);
        assertThat(invoice.getContractId()).isEqualTo(5L);
        assertThat(invoice.getAmount()).isEqualByComparingTo("2000.00");
        assertThat(invoice.getTax()).isEqualByComparingTo("380.00");
        assertThat(invoice.getTotal()).isEqualByComparingTo("2380.00");

        verify(notificationService).createNotification(
                eq(1L), eq(10L), eq("Facture générée depuis le contrat"), anyString(), eq("INVOICE")
        );
    }

    @Test
    @DisplayName("createInvoiceFromContract — doit lever une exception si le contrat n'existe pas")
    void createInvoiceFromContract_shouldThrowIfContractNotFound() {
        when(contractRepository.findById(99L)).thenReturn(null);

        assertThatThrownBy(() -> invoiceService.createInvoiceFromContract(99L, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("getAllInvoices — doit retourner la liste des factures")
    void getAllInvoices_shouldReturnInvoices() {
        when(invoiceRepository.findAll()).thenReturn(List.of(sampleInvoice));

        List<Invoice> invoices = invoiceService.getAllInvoices();

        assertThat(invoices).hasSize(1);
    }

    @Test
    @DisplayName("getInvoicesByClientId — doit filtrer par clientId")
    void getInvoicesByClientId_shouldFilterByClientId() {
        when(invoiceRepository.findByClientId(10L)).thenReturn(List.of(sampleInvoice));

        List<Invoice> invoices = invoiceService.getInvoicesByClientId(10L);

        assertThat(invoices).hasSize(1);
    }

    @Test
    @DisplayName("updatePaymentStatus — doit modifier le statut de paiement et émettre une notification")
    void updatePaymentStatus_shouldUpdateStatusAndNotify() {
        when(invoiceRepository.findById(1L)).thenReturn(sampleInvoice);
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));

        Invoice updated = invoiceService.updatePaymentStatus(1L, "Paid");

        assertThat(updated.getPaymentStatus()).isEqualTo("Paid");
        verify(notificationService).createNotification(
                eq(1L), eq(10L), eq("Statut de Paiement Mis à Jour"), anyString(), eq("INVOICE")
        );
    }

    @Test
    @DisplayName("deleteInvoice — doit supprimer la facture par ID")
    void deleteInvoice_shouldDeleteInvoice() {
        when(invoiceRepository.findById(1L)).thenReturn(sampleInvoice);

        invoiceService.deleteInvoice(1L);

        verify(invoiceRepository).deleteById(1L);
    }

    @Test
    @DisplayName("generateInvoicePdf — doit appeler le service PDF et retourner le flux")
    void generateInvoicePdf_shouldReturnPdf() {
        when(invoiceRepository.findById(1L)).thenReturn(sampleInvoice);
        ByteArrayInputStream fakePdf = new ByteArrayInputStream(new byte[]{1, 2, 3});
        when(pdfGeneratorService.generatePdfDocument(anyString(), anyString(), anyString(), anyString(), any(), anyString(), anyString(), any()))
                .thenReturn(fakePdf);

        ByteArrayInputStream pdf = invoiceService.generateInvoicePdf(1L);

        assertThat(pdf).isNotNull();
    }
}
