package com.Kernova.ERP.service.pdf;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

@DisplayName("PdfGeneratorService — Unit Tests")
class PdfGeneratorServiceTest {

    private PdfGeneratorService pdfGeneratorService;

    @BeforeEach
    void setUp() {
        pdfGeneratorService = new PdfGeneratorService();
    }

    @Test
    @DisplayName("generatePdfDocument — doit générer un flux PDF valide non vide")
    void generatePdfDocument_shouldGenerateNonEmptyPdfStream() {
        ByteArrayInputStream stream = pdfGeneratorService.generatePdfDocument(
                "Facture",
                "FAC-2026-001",
                "Facture Maintenance",
                "TechCorp",
                new BigDecimal("1500.00"),
                "Paid",
                "Description des prestations",
                LocalDate.now()
        );

        assertThat(stream).isNotNull();
        byte[] bytes = stream.readAllBytes();
        assertThat(bytes).isNotEmpty();
        // Standard PDF magic bytes start with %PDF
        String header = new String(bytes, 0, 4);
        assertThat(header).isEqualTo("%PDF");
    }

    @Test
    @DisplayName("generatePdfDocument — doit gérer les valeurs nulles sans crash")
    void generatePdfDocument_shouldHandleNullFieldsGracefully() {
        ByteArrayInputStream stream = pdfGeneratorService.generatePdfDocument(
                "Devis",
                "DEV-001",
                null,
                null,
                null,
                null,
                null,
                null
        );

        assertThat(stream).isNotNull();
        byte[] bytes = stream.readAllBytes();
        assertThat(bytes).isNotEmpty();
    }
}
