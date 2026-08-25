package com.Kernova.ERP.service.invoice;

import com.Kernova.ERP.domain.model.Contract;
import com.Kernova.ERP.domain.model.Invoice;
import com.Kernova.ERP.domain.repository.ContractRepository;
import com.Kernova.ERP.domain.repository.InvoiceRepository;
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
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final ContractRepository contractRepository;
    private final NotificationService notificationService;
    private final PdfGeneratorService pdfGeneratorService;

    public InvoiceService(InvoiceRepository invoiceRepository,
                          ContractRepository contractRepository,
                          NotificationService notificationService,
                          PdfGeneratorService pdfGeneratorService) {
        this.invoiceRepository = invoiceRepository;
        this.contractRepository = contractRepository;
        this.notificationService = notificationService;
        this.pdfGeneratorService = pdfGeneratorService;
    }

    @Transactional
    public Invoice createInvoice(Invoice invoice) {
        if (invoice.getReference() == null || invoice.getReference().isBlank()) {
            invoice.setReference("FAC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        if (invoice.getPaymentStatus() == null || invoice.getPaymentStatus().isBlank()) {
            invoice.setPaymentStatus("Pending");
        }
        if (invoice.getIssueDate() == null) {
            invoice.setIssueDate(LocalDate.now());
        }
        if (invoice.getDueDate() == null) {
            invoice.setDueDate(invoice.getIssueDate().plusDays(30));
        }

        BigDecimal amt = invoice.getAmount() != null ? invoice.getAmount() : BigDecimal.ZERO;
        BigDecimal tx = invoice.getTax() != null ? invoice.getTax() : BigDecimal.ZERO;
        invoice.setTotal(amt.add(tx));

        Invoice saved = invoiceRepository.save(invoice);

        notificationService.createNotification(
                saved.getAdminId(),
                saved.getClientId(),
                "Nouvelle Facture Créée",
                "La facture Réf: " + saved.getReference() + " d'un montant de " + saved.getTotal() + " TND a été émise.",
                "INVOICE"
        );

        return saved;
    }

    @Transactional
    public Invoice createInvoiceFromContract(Long contractId, BigDecimal taxPercentage) {
        Contract contract = contractRepository.findById(contractId);
        if (contract == null) {
            throw new IllegalArgumentException("Contract not found with id: " + contractId);
        }

        BigDecimal amount = contract.getAmount() != null ? contract.getAmount() : BigDecimal.ZERO;
        BigDecimal taxRate = taxPercentage != null ? taxPercentage : new BigDecimal("19.00");
        BigDecimal taxAmount = amount.multiply(taxRate).divide(new BigDecimal("100"));

        Invoice invoice = new Invoice();
        invoice.setClientId(contract.getClientId());
        invoice.setContractId(contract.getIdContract());
        invoice.setAdminId(contract.getAdminId());
        invoice.setReference("FAC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        invoice.setAmount(amount);
        invoice.setTax(taxAmount);
        invoice.setTotal(amount.add(taxAmount));
        invoice.setPaymentStatus("Pending");
        invoice.setIssueDate(LocalDate.now());
        invoice.setDueDate(LocalDate.now().plusDays(30));

        Invoice saved = invoiceRepository.save(invoice);

        notificationService.createNotification(
                saved.getAdminId(),
                saved.getClientId(),
                "Facture générée depuis le contrat",
                "La facture " + saved.getReference() + " a été générée depuis le contrat " + contract.getReference(),
                "INVOICE"
        );

        return saved;
    }

    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    public List<Invoice> getInvoicesByClientId(Long clientId) {
        return invoiceRepository.findByClientId(clientId);
    }

    public Invoice getInvoiceById(Long id) {
        Invoice invoice = invoiceRepository.findById(id);
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice not found with id: " + id);
        }
        return invoice;
    }

    @Transactional
    public Invoice updatePaymentStatus(Long id, String paymentStatus) {
        Invoice invoice = getInvoiceById(id);
        invoice.setPaymentStatus(paymentStatus);
        Invoice saved = invoiceRepository.save(invoice);

        notificationService.createNotification(
                saved.getAdminId(),
                saved.getClientId(),
                "Statut de Paiement Mis à Jour",
                "La facture " + saved.getReference() + " est maintenant: " + paymentStatus,
                "INVOICE"
        );

        return saved;
    }

    @Transactional
    public void deleteInvoice(Long id) {
        getInvoiceById(id);
        invoiceRepository.deleteById(id);
    }

    public ByteArrayInputStream generateInvoicePdf(Long id) {
        Invoice invoice = getInvoiceById(id);
        return pdfGeneratorService.generatePdfDocument(
                "Facture",
                invoice.getReference(),
                "Facture pour Client #" + invoice.getClientId(),
                "Client #" + invoice.getClientId(),
                invoice.getTotal(),
                invoice.getPaymentStatus(),
                "Montant HT: " + invoice.getAmount() + " TND | TVA: " + invoice.getTax() + " TND | Date d'échéance: " + invoice.getDueDate(),
                invoice.getIssueDate()
        );
    }
}
