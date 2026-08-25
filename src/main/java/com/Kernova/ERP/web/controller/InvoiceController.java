package com.Kernova.ERP.web.controller;

import com.Kernova.ERP.domain.model.Invoice;
import com.Kernova.ERP.service.invoice.InvoiceService;
import com.Kernova.ERP.web.dto.InvoiceDto;
import com.Kernova.ERP.web.mapper.InvoiceMapper;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final InvoiceMapper invoiceMapper;

    public InvoiceController(InvoiceService invoiceService, InvoiceMapper invoiceMapper) {
        this.invoiceService = invoiceService;
        this.invoiceMapper = invoiceMapper;
    }

    @PostMapping
    public ResponseEntity<InvoiceDto> createInvoice(@RequestBody InvoiceDto dto) {
        Invoice invoice = invoiceMapper.toDomain(dto);
        Invoice created = invoiceService.createInvoice(invoice);
        return ResponseEntity.status(HttpStatus.CREATED).body(invoiceMapper.toDto(created));
    }

    @PostMapping("/from-contract/{contractId}")
    public ResponseEntity<InvoiceDto> createFromContract(
            @PathVariable Long contractId,
            @RequestParam(required = false, defaultValue = "19.00") BigDecimal taxPercentage) {
        Invoice created = invoiceService.createInvoiceFromContract(contractId, taxPercentage);
        return ResponseEntity.status(HttpStatus.CREATED).body(invoiceMapper.toDto(created));
    }

    @GetMapping
    public ResponseEntity<List<InvoiceDto>> getInvoices(@RequestParam(required = false) Long clientId) {
        List<Invoice> invoices = clientId != null ? invoiceService.getInvoicesByClientId(clientId) : invoiceService.getAllInvoices();
        List<InvoiceDto> dtos = invoices.stream().map(invoiceMapper::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<InvoiceDto> getInvoiceById(@PathVariable Long id) {
        Invoice invoice = invoiceService.getInvoiceById(id);
        return ResponseEntity.ok(invoiceMapper.toDto(invoice));
    }

    @PatchMapping("/{id}/payment-status")
    public ResponseEntity<InvoiceDto> updatePaymentStatus(@PathVariable Long id, @RequestParam String status) {
        Invoice updated = invoiceService.updatePaymentStatus(id, status);
        return ResponseEntity.ok(invoiceMapper.toDto(updated));
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<InputStreamResource> generatePdf(@PathVariable Long id) {
        ByteArrayInputStream pdfStream = invoiceService.generateInvoicePdf(id);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "inline; filename=facture-" + id + ".pdf");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(pdfStream));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInvoice(@PathVariable Long id) {
        invoiceService.deleteInvoice(id);
        return ResponseEntity.noContent().build();
    }
}
