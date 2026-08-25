package com.Kernova.ERP.web.controller;

import com.Kernova.ERP.domain.model.Quote;
import com.Kernova.ERP.service.quote.QuoteService;
import com.Kernova.ERP.web.dto.QuoteDto;
import com.Kernova.ERP.web.mapper.QuoteMapper;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/quotes")
public class QuoteController {

    private final QuoteService quoteService;
    private final QuoteMapper quoteMapper;

    public QuoteController(QuoteService quoteService, QuoteMapper quoteMapper) {
        this.quoteService = quoteService;
        this.quoteMapper = quoteMapper;
    }

    @PostMapping
    public ResponseEntity<QuoteDto> createQuote(@RequestBody QuoteDto dto) {
        Quote quote = quoteMapper.toDomain(dto);
        Quote created = quoteService.createQuote(quote);
        return ResponseEntity.status(HttpStatus.CREATED).body(quoteMapper.toDto(created));
    }

    @GetMapping
    public ResponseEntity<List<QuoteDto>> getQuotes(@RequestParam(required = false) Long clientId) {
        List<Quote> quotes = clientId != null ? quoteService.getQuotesByClientId(clientId) : quoteService.getAllQuotes();
        List<QuoteDto> dtos = quotes.stream().map(quoteMapper::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuoteDto> getQuoteById(@PathVariable Long id) {
        Quote quote = quoteService.getQuoteById(id);
        return ResponseEntity.ok(quoteMapper.toDto(quote));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<QuoteDto> updateStatus(@PathVariable Long id, @RequestParam String status) {
        Quote updated = quoteService.updateStatus(id, status);
        return ResponseEntity.ok(quoteMapper.toDto(updated));
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<InputStreamResource> generatePdf(@PathVariable Long id) {
        ByteArrayInputStream pdfStream = quoteService.generateQuotePdf(id);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "inline; filename=devis-" + id + ".pdf");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(pdfStream));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuote(@PathVariable Long id) {
        quoteService.deleteQuote(id);
        return ResponseEntity.noContent().build();
    }
}
