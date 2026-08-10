package com.Kernova.ERP.service.client;

import com.Kernova.ERP.domain.model.Client;
import com.Kernova.ERP.domain.repository.ClientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Transactional
    public Client createClient(Client client) {
        if (client.getReference() == null || client.getReference().isBlank()) {
            client.setReference("CLI-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        if (client.getEmail() != null && clientRepository.existsByEmail(client.getEmail())) {
            throw new IllegalArgumentException("Client with email " + client.getEmail() + " already exists.");
        }
        client.setCreatedAt(LocalDateTime.now());
        client.setUpdatedAt(LocalDateTime.now());
        return clientRepository.save(client);
    }

    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    public Client getClientById(Long id) {
        Client client = clientRepository.findById(id);
        if (client == null) {
            throw new IllegalArgumentException("Client not found with id: " + id);
        }
        return client;
    }

    public List<Client> searchClients(String query, String sector, String city, String country) {
        return clientRepository.search(query, sector, city, country);
    }

    @Transactional
    public Client updateClient(Long id, Client updatedClient) {
        Client existing = getClientById(id);
        
        existing.setCompanyName(updatedClient.getCompanyName());
        existing.setLogo(updatedClient.getLogo());
        existing.setSector(updatedClient.getSector());
        existing.setWebsite(updatedClient.getWebsite());
        existing.setEmail(updatedClient.getEmail());
        existing.setPhone(updatedClient.getPhone());
        existing.setFax(updatedClient.getFax());
        existing.setAddress(updatedClient.getAddress());
        existing.setCity(updatedClient.getCity());
        existing.setPostalCode(updatedClient.getPostalCode());
        existing.setCountry(updatedClient.getCountry());
        existing.setSource(updatedClient.getSource());
        existing.setDescription(updatedClient.getDescription());
        existing.setScore(updatedClient.getScore());
        existing.setUpdatedAt(LocalDateTime.now());

        return clientRepository.save(existing);
    }

    @Transactional
    public void deleteClient(Long id) {
        getClientById(id); // Ensures client exists
        clientRepository.deleteById(id);
    }
}
