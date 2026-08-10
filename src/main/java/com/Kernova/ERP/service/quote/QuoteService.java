package com.Kernova.ERP.service.quote;

import com.Kernova.ERP.domain.model.Quote;
import com.Kernova.ERP.domain.repository.QuoteRepository;
import com.Kernova.ERP.service.notification.NotificationService;
import com.Kernova.ERP.service.pdf.PdfGeneratorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class QuoteService {

    private final QuoteRepository quoteRepository;
    private final NotificationService notificationService;
    private final PdfGeneratorService pdfGeneratorService;

    public QuoteService(QuoteRepository quoteRepository,
                        NotificationService notificationService,
                        PdfGeneratorService pdfGeneratorService) {
        this.quoteRepository = quoteRepository;
        this.notificationService = notificationService;
        this.pdfGeneratorService = pdfGeneratorService;
    }

    @Transactional
    public Quote createQuote(Quote quote) {
        if (quote.getReference() == null || quote.getReference().isBlank()) {
            quote.setReference("DEV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        if (quote.getStatus() == null || quote.getStatus().isBlank()) {
            quote.setStatus("Draft");
        }
        if (quote.getIssueDate() == null) {
            quote.setIssueDate(LocalDate.now());
        }
        
        // Calculate Total
        BigDecimal amt = quote.getAmount() != null ? quote.getAmount() : BigDecimal.ZERO;
        BigDecimal tx = quote.getTax() != null ? quote.getTax() : BigDecimal.ZERO;
        BigDecimal disc = quote.getDiscount() != null ? quote.getDiscount() : BigDecimal.ZERO;
        quote.setTotal(amt.add(tx).subtract(disc));

        Quote saved = quoteRepository.save(quote);

        // Auto notification trigger
        notificationService.createNotification(
                saved.getAdminId(),
                saved.getClientId(),
                "Nouveau Devis Créé",
                "Le devis '" + saved.getTitle() + "' (Réf: " + saved.getReference() + ") d'un montant de " + saved.getTotal() + " TND a été créé.",
                "QUOTE"
        );

        return saved;
    }

    public List<Quote> getAllQuotes() {
        return quoteRepository.findAll();
    }

    public List<Quote> getQuotesByClientId(Long clientId) {
        return quoteRepository.findByClientId(clientId);
    }

    public Quote getQuoteById(Long id) {
        Quote quote = quoteRepository.findById(id);
        if (quote == null) {
            throw new IllegalArgumentException("Quote not found with id: " + id);
        }
        return quote;
    }

    @Transactional
    public Quote updateStatus(Long id, String status) {
        Quote quote = getQuoteById(id);
        quote.setStatus(status);
        Quote saved = quoteRepository.save(quote);

        notificationService.createNotification(
                saved.getAdminId(),
                saved.getClientId(),
                "Statut du Devis Mis à Jour",
                "Le devis '" + saved.getTitle() + "' a changé de statut: " + status,
                "QUOTE"
        );

        return saved;
    }

    @Transactional
    public void deleteQuote(Long id) {
        getQuoteById(id);
        quoteRepository.deleteById(id);
    }

    public ByteArrayInputStream generateQuotePdf(Long id) {
        Quote quote = getQuoteById(id);
        return pdfGeneratorService.generatePdfDocument(
                "Devis",
                quote.getReference(),
                quote.getTitle(),
                "Client #" + quote.getClientId(),
                quote.getTotal(),
                quote.getStatus(),
                "Montant: " + quote.getAmount() + " | Taxe: " + quote.getTax() + " | Remise: " + quote.getDiscount(),
                quote.getIssueDate()
        );
    }
}
