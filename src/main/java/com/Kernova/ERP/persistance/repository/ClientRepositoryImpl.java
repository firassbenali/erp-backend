package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.Client;
import com.Kernova.ERP.domain.model.Contact;
import com.Kernova.ERP.domain.repository.ClientRepository;
import com.Kernova.ERP.persistance.entity.ClientEntity;
import com.Kernova.ERP.persistance.entity.ContactEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ClientRepositoryImpl implements ClientRepository {

    private final JpaClientRepository jpaClientRepository;

    public ClientRepositoryImpl(JpaClientRepository jpaClientRepository) {
        this.jpaClientRepository = jpaClientRepository;
    }

    @Override
    public Client save(Client client) {
        ClientEntity entity = toEntity(client);
        ClientEntity saved = jpaClientRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<Client> findAll() {
        return jpaClientRepository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Client findById(Long id) {
        return jpaClientRepository.findById(id)
                .map(this::toDomain)
                .orElse(null);
    }

    @Override
    public Client findByReference(String reference) {
        return jpaClientRepository.findByReference(reference)
                .map(this::toDomain)
                .orElse(null);
    }

    @Override
    public Client findByEmail(String email) {
        return jpaClientRepository.findByEmail(email)
                .map(this::toDomain)
                .orElse(null);
    }

    @Override
    public List<Client> search(String query, String sector, String city, String country) {
        return jpaClientRepository.searchClients(query, sector, city, country).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        jpaClientRepository.deleteById(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaClientRepository.existsByEmail(email);
    }

    @Override
    public boolean existsByReference(String reference) {
        return jpaClientRepository.existsByReference(reference);
    }

    public ClientEntity toEntity(Client domain) {
        if (domain == null) return null;
        ClientEntity entity = ClientEntity.builder()
                .idClient(domain.getIdClient())
                .userId(domain.getUserId())
                .reference(domain.getReference())
                .companyName(domain.getCompanyName())
                .logo(domain.getLogo())
                .sector(domain.getSector())
                .website(domain.getWebsite())
                .email(domain.getEmail())
                .phone(domain.getPhone())
                .fax(domain.getFax())
                .address(domain.getAddress())
                .city(domain.getCity())
                .postalCode(domain.getPostalCode())
                .country(domain.getCountry())
                .source(domain.getSource())
                .description(domain.getDescription())
                .score(domain.getScore())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();

        if (domain.getContacts() != null) {
            List<ContactEntity> contactEntities = domain.getContacts().stream()
                    .map(c -> {
                        ContactEntity ce = toContactEntity(c);
                        ce.setClient(entity);
                        return ce;
                    })
                    .collect(Collectors.toList());
            entity.setContacts(contactEntities);
        }
        return entity;
    }

    public Client toDomain(ClientEntity entity) {
        if (entity == null) return null;
        List<Contact> contacts = null;
        if (entity.getContacts() != null && org.hibernate.Hibernate.isInitialized(entity.getContacts())) {
            contacts = entity.getContacts().stream()
                    .map(this::toContactDomain)
                    .collect(Collectors.toList());
        }
        return new Client(
                entity.getIdClient(),
                entity.getUserId(),
                entity.getReference(),
                entity.getCompanyName(),
                entity.getLogo(),
                entity.getSector(),
                entity.getWebsite(),
                entity.getEmail(),
                entity.getPhone(),
                entity.getFax(),
                entity.getAddress(),
                entity.getCity(),
                entity.getPostalCode(),
                entity.getCountry(),
                entity.getSource(),
                entity.getDescription(),
                entity.getScore(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                contacts
        );
    }

    private ContactEntity toContactEntity(Contact c) {
        if (c == null) return null;
        return ContactEntity.builder()
                .idContact(c.getIdContact())
                .firstName(c.getFirstName())
                .lastName(c.getLastName())
                .position(c.getPosition())
                .department(c.getDepartment())
                .email(c.getEmail())
                .phone(c.getPhone())
                .mobile(c.getMobile())
                .isPrimary(c.isPrimary())
                .notes(c.getNotes())
                .build();
    }

    private Contact toContactDomain(ContactEntity ce) {
        if (ce == null) return null;
        return new Contact(
                ce.getIdContact(),
                ce.getClient() != null ? ce.getClient().getIdClient() : null,
                ce.getFirstName(),
                ce.getLastName(),
                ce.getPosition(),
                ce.getDepartment(),
                ce.getEmail(),
                ce.getPhone(),
                ce.getMobile(),
                ce.getIsPrimary() != null ? ce.getIsPrimary() : false,
                ce.getNotes()
        );
    }
}
