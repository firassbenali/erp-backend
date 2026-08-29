package com.Kernova.ERP.service.client;

import com.Kernova.ERP.domain.model.Client;
import com.Kernova.ERP.domain.model.Role;
import com.Kernova.ERP.domain.model.User;
import com.Kernova.ERP.domain.repository.ClientRepository;
import com.Kernova.ERP.domain.repository.RoleRepository;
import com.Kernova.ERP.domain.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public ClientService(ClientRepository clientRepository,
                         UserRepository userRepository,
                         RoleRepository roleRepository,
                         PasswordEncoder passwordEncoder) {
        this.clientRepository = clientRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Creates a new client and automatically creates a User account (role = CLIENT)
     * linked to the client. The admin provides an initialPassword when calling this method.
     *
     * @param client          the client domain object
     * @param initialPassword the password the client will use to log in (plain text)
     * @return the saved Client with its userId populated
     */
    @Transactional
    public Client createClient(Client client, String initialPassword) {
        if (client.getReference() == null || client.getReference().isBlank()) {
            client.setReference("CLI-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        if (client.getEmail() != null && clientRepository.existsByEmail(client.getEmail())) {
            throw new IllegalArgumentException("Client with email " + client.getEmail() + " already exists.");
        }
        client.setCreatedAt(LocalDateTime.now());
        client.setUpdatedAt(LocalDateTime.now());

        // Auto-create a User account for this client
        if (client.getEmail() != null && !client.getEmail().isBlank()) {
            if (!userRepository.existsByEmail(client.getEmail())) {
                String rawPassword = (initialPassword != null && !initialPassword.isBlank())
                        ? initialPassword
                        : "client123"; // default fallback password

                Role clientRole = roleRepository.findByName("CLIENT").orElseGet(() -> {
                    Role r = new Role();
                    r.setName("CLIENT");
                    return roleRepository.save(r);
                });

                User clientUser = new User();
                clientUser.setUsername(client.getCompanyName() != null ? client.getCompanyName() : client.getEmail());
                clientUser.setEmail(client.getEmail());
                clientUser.setPassword(passwordEncoder.encode(rawPassword));
                clientUser.setStatus("ACTIVE");
                clientUser.setRole(clientRole);
                clientUser.setCreatedAt(LocalDateTime.now());

                User savedUser = userRepository.save(clientUser);
                client.setUserId(savedUser.getId());
            } else {
                // User account already exists — link it
                userRepository.findByEmail(client.getEmail())
                        .ifPresent(u -> client.setUserId(u.getId()));
            }
        }

        return clientRepository.save(client);
    }

    /**
     * Legacy overload used by DataInitializer and existing code that doesn't supply a password.
     */
    @Transactional
    public Client createClient(Client client) {
        return createClient(client, null);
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

    public Client getClientByUserId(Long userId) {
        return clientRepository.findAll().stream()
                .filter(c -> userId.equals(c.getUserId()))
                .findFirst()
                .orElse(null);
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
