package com.Kernova.ERP.web.controller;

import com.Kernova.ERP.domain.model.Contract;
import com.Kernova.ERP.service.contract.ContractService;
import com.Kernova.ERP.web.dto.ContractDto;
import com.Kernova.ERP.web.mapper.ContractMapper;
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
@RequestMapping("/api/contracts")
public class ContractController {

    private final ContractService contractService;
    private final ContractMapper contractMapper;

    public ContractController(ContractService contractService, ContractMapper contractMapper) {
        this.contractService = contractService;
        this.contractMapper = contractMapper;
    }

    @PostMapping
    public ResponseEntity<ContractDto> createContract(@RequestBody ContractDto dto) {
        Contract contract = contractMapper.toDomain(dto);
        Contract created = contractService.createContract(contract);
        return ResponseEntity.status(HttpStatus.CREATED).body(contractMapper.toDto(created));
    }

    @GetMapping
    public ResponseEntity<List<ContractDto>> getContracts(@RequestParam(required = false) Long clientId) {
        List<Contract> contracts = clientId != null ? contractService.getContractsByClientId(clientId) : contractService.getAllContracts();
        List<ContractDto> dtos = contracts.stream().map(contractMapper::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContractDto> getContractById(@PathVariable Long id) {
        Contract contract = contractService.getContractById(id);
        return ResponseEntity.ok(contractMapper.toDto(contract));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ContractDto> updateStatus(@PathVariable Long id, @RequestParam String status) {
        Contract updated = contractService.updateStatus(id, status);
        return ResponseEntity.ok(contractMapper.toDto(updated));
    }

    @PostMapping("/{id}/sign")
    public ResponseEntity<ContractDto> signContract(@PathVariable Long id, @RequestParam String signedBy) {
        Contract updated = contractService.signContract(id, signedBy);
        return ResponseEntity.ok(contractMapper.toDto(updated));
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<InputStreamResource> generatePdf(@PathVariable Long id) {
        ByteArrayInputStream pdfStream = contractService.generateContractPdf(id);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "inline; filename=contract-" + id + ".pdf");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(pdfStream));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteContract(@PathVariable Long id) {
        contractService.deleteContract(id);
        return ResponseEntity.noContent().build();
    }
}
