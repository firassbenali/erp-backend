package com.Kernova.ERP.service.contract;

import com.Kernova.ERP.domain.model.Contract;
import com.Kernova.ERP.domain.repository.ContractRepository;
import com.Kernova.ERP.service.notification.NotificationService;
import com.Kernova.ERP.service.pdf.PdfGeneratorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ContractService {

    private final ContractRepository contractRepository;
    private final NotificationService notificationService;
    private final PdfGeneratorService pdfGeneratorService;

    public ContractService(ContractRepository contractRepository,
                           NotificationService notificationService,
                           PdfGeneratorService pdfGeneratorService) {
        this.contractRepository = contractRepository;
        this.notificationService = notificationService;
        this.pdfGeneratorService = pdfGeneratorService;
    }

    @Transactional
    public Contract createContract(Contract contract) {
        if (contract.getReference() == null || contract.getReference().isBlank()) {
            contract.setReference("CTR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        if (contract.getStatus() == null || contract.getStatus().isBlank()) {
            contract.setStatus("Draft");
        }
        if (contract.getCurrency() == null) {
            contract.setCurrency("TND");
        }
        contract.setCreatedAt(LocalDateTime.now());
        Contract saved = contractRepository.save(contract);

        // Trigger Notification
        notificationService.createNotification(
                saved.getAdminId(),
                saved.getClientId(),
                "Nouveau contrat créé",
                "Le contrat '" + saved.getTitle() + "' (Réf: " + saved.getReference() + ") a été créé avec le statut " + saved.getStatus(),
                "CONTRACT"
        );

        return saved;
    }

    public List<Contract> getAllContracts() {
        return contractRepository.findAll();
    }

    public List<Contract> getContractsByClientId(Long clientId) {
        return contractRepository.findByClientId(clientId);
    }

    public Contract getContractById(Long id) {
        Contract contract = contractRepository.findById(id);
        if (contract == null) {
            throw new IllegalArgumentException("Contract not found with id: " + id);
        }
        return contract;
    }

    @Transactional
    public Contract updateStatus(Long id, String status) {
        Contract contract = getContractById(id);
        contract.setStatus(status);
        Contract saved = contractRepository.save(contract);

        notificationService.createNotification(
                saved.getAdminId(),
                saved.getClientId(),
                "Mise à jour du statut du contrat",
                "Le contrat '" + saved.getTitle() + "' est maintenant: " + status,
                "CONTRACT"
        );

        return saved;
    }

    @Transactional
    public Contract signContract(Long id, String signedBy) {
        Contract contract = getContractById(id);
        contract.setSignedBy(signedBy);
        contract.setSignedDate(LocalDate.now());
        contract.setStatus("Active");
        Contract saved = contractRepository.save(contract);

        notificationService.createNotification(
                saved.getAdminId(),
                saved.getClientId(),
                "Contrat Signé",
                "Le contrat '" + saved.getTitle() + "' a été signé par " + signedBy,
                "CONTRACT"
        );

        return saved;
    }

    @Transactional
    public void deleteContract(Long id) {
        getContractById(id);
        contractRepository.deleteById(id);
    }

    public ByteArrayInputStream generateContractPdf(Long id) {
        Contract contract = getContractById(id);
        return pdfGeneratorService.generatePdfDocument(
                "Contrat",
                contract.getReference(),
                contract.getTitle(),
                "Client #" + contract.getClientId(),
                contract.getAmount(),
                contract.getStatus(),
                contract.getDescription(),
                contract.getStartDate()
        );
    }
}
