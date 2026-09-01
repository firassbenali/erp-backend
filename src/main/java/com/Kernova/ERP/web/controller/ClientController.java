package com.Kernova.ERP.web.controller;

import com.Kernova.ERP.domain.model.Client;
import com.Kernova.ERP.domain.model.Contact;
import com.Kernova.ERP.service.client.ClientService;
import com.Kernova.ERP.service.client.ContactService;
import com.Kernova.ERP.web.dto.ClientDto;
import com.Kernova.ERP.web.dto.ContactDto;
import com.Kernova.ERP.web.mapper.ClientMapper;
import com.Kernova.ERP.web.mapper.ContactMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;
    private final ContactService contactService;
    private final ClientMapper clientMapper;
    private final ContactMapper contactMapper;

    public ClientController(ClientService clientService, ContactService contactService, ClientMapper clientMapper, ContactMapper contactMapper) {
        this.clientService = clientService;
        this.contactService = contactService;
        this.clientMapper = clientMapper;
        this.contactMapper = contactMapper;
    }

    // --- CLIENT ENDPOINTS ---

    @PostMapping
    public ResponseEntity<ClientDto> createClient(@RequestBody ClientDto dto) {
        Client client = clientMapper.toDomain(dto);
        String passwordToUse = dto.getInitialPassword() != null ? dto.getInitialPassword() : dto.getPassword();
        Client created = clientService.createClient(client, passwordToUse, dto.getCreateAccount());
        return ResponseEntity.status(HttpStatus.CREATED).body(clientMapper.toDto(created));
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<ClientDto> getClientByUserId(@PathVariable Long userId) {
        Client client = clientService.getClientByUserId(userId);
        if (client == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(clientMapper.toDto(client));
    }

    @GetMapping
    public ResponseEntity<List<ClientDto>> getClients(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String sector,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String country) {
        List<Client> clients;
        if (query != null || sector != null || city != null || country != null) {
            clients = clientService.searchClients(query, sector, city, country);
        } else {
            clients = clientService.getAllClients();
        }
        List<ClientDto> dtos = clients.stream().map(clientMapper::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClientDto> getClientById(@PathVariable Long id) {
        Client client = clientService.getClientById(id);
        return ResponseEntity.ok(clientMapper.toDto(client));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClientDto> updateClient(@PathVariable Long id, @RequestBody ClientDto dto) {
        Client client = clientMapper.toDomain(dto);
        String passwordToUse = dto.getInitialPassword() != null ? dto.getInitialPassword() : dto.getPassword();
        Client updated = clientService.updateClient(id, client, passwordToUse, dto.getCreateAccount());
        return ResponseEntity.ok(clientMapper.toDto(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClient(@PathVariable Long id) {
        clientService.deleteClient(id);
        return ResponseEntity.noContent().build();
    }

    // --- CONTACT ENDPOINTS ---

    @PostMapping("/{clientId}/contacts")
    public ResponseEntity<ContactDto> addContact(@PathVariable Long clientId, @RequestBody ContactDto dto) {
        Contact contact = contactMapper.toDomain(dto);
        Contact created = contactService.addContact(clientId, contact);
        return ResponseEntity.status(HttpStatus.CREATED).body(contactMapper.toDto(created));
    }

    @GetMapping("/{clientId}/contacts")
    public ResponseEntity<List<ContactDto>> getContactsByClient(@PathVariable Long clientId) {
        List<ContactDto> dtos = contactService.getContactsByClientId(clientId).stream()
                .map(contactMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/{clientId}/contacts/{contactId}")
    public ResponseEntity<ContactDto> updateContact(@PathVariable Long clientId, @PathVariable Long contactId, @RequestBody ContactDto dto) {
        Contact contact = contactMapper.toDomain(dto);
        Contact updated = contactService.updateContact(contactId, contact);
        return ResponseEntity.ok(contactMapper.toDto(updated));
    }

    @PatchMapping("/{clientId}/contacts/{contactId}/primary")
    public ResponseEntity<ContactDto> setPrimaryContact(@PathVariable Long clientId, @PathVariable Long contactId) {
        Contact updated = contactService.setPrimaryContact(clientId, contactId);
        return ResponseEntity.ok(contactMapper.toDto(updated));
    }

    @DeleteMapping("/{clientId}/contacts/{contactId}")
    public ResponseEntity<Void> deleteContact(@PathVariable Long clientId, @PathVariable Long contactId) {
        contactService.deleteContact(contactId);
        return ResponseEntity.noContent().build();
    }
}
