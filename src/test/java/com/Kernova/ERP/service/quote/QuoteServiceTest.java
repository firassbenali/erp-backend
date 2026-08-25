package com.Kernova.ERP.service.quote;

import com.Kernova.ERP.domain.model.Quote;
import com.Kernova.ERP.domain.repository.QuoteRepository;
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
@DisplayName("QuoteService — Unit Tests")
class QuoteServiceTest {

    @Mock
    private QuoteRepository quoteRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private PdfGeneratorService pdfGeneratorService;

    @InjectMocks
    private QuoteService quoteService;

    private Quote sampleQuote;

    @BeforeEach
    void setUp() {
        sampleQuote = new Quote();
        sampleQuote.setIdQuote(1L);
        sampleQuote.setClientId(10L);
        sampleQuote.setAdminId(1L);
        sampleQuote.setReference("DEV-2026-001");
        sampleQuote.setTitle("Devis Solution ERP");
        sampleQuote.setAmount(new BigDecimal("5000.00"));
        sampleQuote.setTax(new BigDecimal("950.00"));
        sampleQuote.setDiscount(new BigDecimal("250.00"));
        sampleQuote.setTotal(new BigDecimal("5700.00"));
        sampleQuote.setStatus("Draft");
        sampleQuote.setIssueDate(LocalDate.now());
        sampleQuote.setExpirationDate(LocalDate.now().plusDays(30));
    }

    @Test
    @DisplayName("createQuote — doit auto-générer la référence et calculer le total (Amount + Tax - Discount)")
    void createQuote_shouldCalculateTotalAndGenerateReference() {
        when(quoteRepository.save(any(Quote.class))).thenAnswer(inv -> inv.getArgument(0));

        Quote input = new Quote();
        input.setClientId(10L);
        input.setAdminId(1L);
        input.setTitle("Devis Refonte Web");
        input.setAmount(new BigDecimal("1000.00"));
        input.setTax(new BigDecimal("190.00"));
        input.setDiscount(new BigDecimal("90.00"));

        Quote result = quoteService.createQuote(input);

        assertThat(result.getReference()).startsWith("DEV-").hasSize(12);
        assertThat(result.getStatus()).isEqualTo("Draft");
        assertThat(result.getTotal()).isEqualByComparingTo("1100.00");
        assertThat(result.getIssueDate()).isEqualTo(LocalDate.now());

        verify(notificationService).createNotification(
                eq(1L), eq(10L), eq("Nouveau Devis Créé"), anyString(), eq("QUOTE")
        );
    }

    @Test
    @DisplayName("getAllQuotes — doit retourner la liste des devis")
    void getAllQuotes_shouldReturnList() {
        when(quoteRepository.findAll()).thenReturn(List.of(sampleQuote));

        List<Quote> quotes = quoteService.getAllQuotes();

        assertThat(quotes).hasSize(1);
        assertThat(quotes.get(0).getTitle()).isEqualTo("Devis Solution ERP");
    }

    @Test
    @DisplayName("getQuotesByClientId — doit filtrer par clientId")
    void getQuotesByClientId_shouldFilterByClient() {
        when(quoteRepository.findByClientId(10L)).thenReturn(List.of(sampleQuote));

        List<Quote> quotes = quoteService.getQuotesByClientId(10L);

        assertThat(quotes).hasSize(1);
    }

    @Test
    @DisplayName("getQuoteById — doit lever une exception si inexistant")
    void getQuoteById_shouldThrowIfNotFound() {
        when(quoteRepository.findById(99L)).thenReturn(null);

        assertThatThrownBy(() -> quoteService.getQuoteById(99L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("updateStatus — doit changer le statut du devis et émettre une notification")
    void updateStatus_shouldUpdateStatusAndNotify() {
        when(quoteRepository.findById(1L)).thenReturn(sampleQuote);
        when(quoteRepository.save(any(Quote.class))).thenAnswer(inv -> inv.getArgument(0));

        Quote updated = quoteService.updateStatus(1L, "Accepted");

        assertThat(updated.getStatus()).isEqualTo("Accepted");
        verify(notificationService).createNotification(
                eq(1L), eq(10L), eq("Statut du Devis Mis à Jour"), anyString(), eq("QUOTE")
        );
    }

    @Test
    @DisplayName("deleteQuote — doit supprimer le devis par ID")
    void deleteQuote_shouldDeleteById() {
        when(quoteRepository.findById(1L)).thenReturn(sampleQuote);

        quoteService.deleteQuote(1L);

        verify(quoteRepository).deleteById(1L);
    }

    @Test
    @DisplayName("generateQuotePdf — doit générer le fichier PDF via le service dédié")
    void generateQuotePdf_shouldReturnPdf() {
        when(quoteRepository.findById(1L)).thenReturn(sampleQuote);
        ByteArrayInputStream fakePdf = new ByteArrayInputStream(new byte[]{1, 2, 3});
        when(pdfGeneratorService.generatePdfDocument(anyString(), anyString(), anyString(), anyString(), any(), anyString(), anyString(), any()))
                .thenReturn(fakePdf);

        ByteArrayInputStream pdf = quoteService.generateQuotePdf(1L);

        assertThat(pdf).isNotNull();
    }
}
