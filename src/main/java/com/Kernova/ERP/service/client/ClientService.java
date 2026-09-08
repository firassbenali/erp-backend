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
    private final com.Kernova.ERP.service.notification.NotificationService notificationService;

    public ClientService(ClientRepository clientRepository,
                         UserRepository userRepository,
                         RoleRepository roleRepository,
                         PasswordEncoder passwordEncoder,
                         com.Kernova.ERP.service.notification.NotificationService notificationService) {
        this.clientRepository = clientRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.notificationService = notificationService;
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
    public Client createClient(Client client, String initialPassword, Boolean createAccount) {
        if (client.getReference() == null || client.getReference().isBlank()) {
            client.setReference("CLI-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        if (client.getEmail() != null && clientRepository.existsByEmail(client.getEmail())) {
            throw new IllegalArgumentException("Client with email " + client.getEmail() + " already exists.");
        }
        client.setCreatedAt(LocalDateTime.now());
        client.setUpdatedAt(LocalDateTime.now());

        // Check if account creation is explicitly requested or password/initialPassword provided
        boolean shouldCreateAccount = Boolean.TRUE.equals(createAccount) || (initialPassword != null && !initialPassword.isBlank());

        if (shouldCreateAccount && client.getEmail() != null && !client.getEmail().isBlank()) {
            if (!userRepository.existsByEmail(client.getEmail())) {
                String rawPassword = (initialPassword != null && !initialPassword.isBlank())
                        ? initialPassword
                        : "client123";

                Role clientRole = roleRepository.findByName("ROLE_CLIENT")
                        .or(() -> roleRepository.findByName("CLIENT"))
                        .orElseGet(() -> {
                            Role r = new Role();
                            r.setName("ROLE_CLIENT");
                            return roleRepository.save(r);
                        });

                User clientUser = new User();
                clientUser.setUsername(client.getEmail());
                clientUser.setEmail(client.getEmail());
                clientUser.setPassword(passwordEncoder.encode(rawPassword));
                clientUser.setStatus("ACTIVE");
                clientUser.setRole(clientRole);
                clientUser.setCreatedAt(LocalDateTime.now());

                User savedUser = userRepository.save(clientUser);
                client.setUserId(savedUser.getId());
            } else {
                userRepository.findByEmail(client.getEmail())
                        .ifPresent(u -> client.setUserId(u.getId()));
            }
        }

        return clientRepository.save(client);
    }

    @Transactional
    public Client createClient(Client client, String initialPassword) {
        return createClient(client, initialPassword, null);
    }

    /**
     * Legacy overload used by DataInitializer and existing code that doesn't supply a password.
     */
    @Transactional
    public Client createClient(Client client) {
        return createClient(client, null, null);
    }

    public List<Client> getAllClients() {
        syncClientAccounts();
        return clientRepository.findAll();
    }

    public void syncClientAccounts() {
        try {
            List<User> allUsers = userRepository.findAll();
            for (User user : allUsers) {
                if (user != null && user.getRole() != null) {
                    String roleName = user.getRole().getName();
                    if (roleName != null && (roleName.equalsIgnoreCase("CLIENT") || roleName.equalsIgnoreCase("ROLE_CLIENT"))) {
                        boolean exists = clientRepository.findAll().stream().anyMatch(c -> Long.valueOf(user.getId()).equals(c.getUserId()) || (user.getEmail() != null && user.getEmail().equalsIgnoreCase(c.getEmail())));
                        if (!exists) {
                            Client client = new Client();
                            client.setUserId(user.getId());
                            client.setEmail(user.getEmail());
                            client.setCompanyName(user.getUsername());
                            client.setReference("CLI-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                            client.setCreatedAt(LocalDateTime.now());
                            client.setUpdatedAt(LocalDateTime.now());
                            clientRepository.save(client);
                        }
                    }
                }
            }
        } catch (Exception e) {
            // Log or ignore if sync fails
        }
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
    public Client updateClient(Long id, Client updatedClient, String password, Boolean createAccount) {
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

        String effectiveEmail = existing.getEmail();
        boolean shouldCreateOrUpdateUser = Boolean.TRUE.equals(createAccount) || (password != null && !password.isBlank());

        if (effectiveEmail != null && !effectiveEmail.isBlank()) {
            if (existing.getUserId() != null) {
                userRepository.findById(existing.getUserId()).ifPresent(user -> {
                    boolean modified = false;
                    if (!effectiveEmail.equals(user.getEmail())) {
                        user.setEmail(effectiveEmail);
                        user.setUsername(effectiveEmail);
                        modified = true;
                    }
                    if (password != null && !password.isBlank()) {
                        user.setPassword(passwordEncoder.encode(password));
                        modified = true;
                    }
                    if (modified) {
                        userRepository.save(user);
                    }
                });
            } else if (shouldCreateOrUpdateUser) {
                if (!userRepository.existsByEmail(effectiveEmail)) {
                    String rawPassword = (password != null && !password.isBlank()) ? password : "client123";
                    Role clientRole = roleRepository.findByName("ROLE_CLIENT")
                            .or(() -> roleRepository.findByName("CLIENT"))
                            .orElseGet(() -> {
                                Role r = new Role();
                                r.setName("ROLE_CLIENT");
                                return roleRepository.save(r);
                            });

                    User clientUser = new User();
                    clientUser.setUsername(effectiveEmail);
                    clientUser.setEmail(effectiveEmail);
                    clientUser.setPassword(passwordEncoder.encode(rawPassword));
                    clientUser.setStatus("ACTIVE");
                    clientUser.setRole(clientRole);
                    clientUser.setCreatedAt(LocalDateTime.now());

                    User savedUser = userRepository.save(clientUser);
                    existing.setUserId(savedUser.getId());
                } else {
                    userRepository.findByEmail(effectiveEmail).ifPresent(u -> {
                        if (password != null && !password.isBlank()) {
                            u.setPassword(passwordEncoder.encode(password));
                            userRepository.save(u);
                        }
                        existing.setUserId(u.getId());
                    });
                }
            }
        }

        Client saved = clientRepository.save(existing);

        // Notify client when their profile/account details are updated by an admin
        if (saved.getUserId() != null) {
            notificationService.createNotification(
                    saved.getUserId(),
                    saved.getIdClient(),
                    "Mise à jour du profil client",
                    "Vos informations de profil client ont été mises à jour par l'administrateur.",
                    "CLIENT_UPDATE"
            );
        }

        return saved;
    }

    @Transactional
    public Client updateClient(Long id, Client updatedClient) {
        return updateClient(id, updatedClient, null, null);
    }

    @Transactional
    public void deleteClient(Long id) {
        getClientById(id); // Ensures client exists
        clientRepository.deleteById(id);
    }
}
