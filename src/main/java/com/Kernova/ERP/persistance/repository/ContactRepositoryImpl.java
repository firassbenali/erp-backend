package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.Contact;
import com.Kernova.ERP.domain.repository.ContactRepository;
import com.Kernova.ERP.persistance.entity.ClientEntity;
import com.Kernova.ERP.persistance.entity.ContactEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ContactRepositoryImpl implements ContactRepository {

    private final JpaContactRepository jpaContactRepository;
    private final JpaClientRepository jpaClientRepository;

    public ContactRepositoryImpl(JpaContactRepository jpaContactRepository, JpaClientRepository jpaClientRepository) {
        this.jpaContactRepository = jpaContactRepository;
        this.jpaClientRepository = jpaClientRepository;
    }

    @Override
    public Contact save(Contact contact) {
        ContactEntity entity = toEntity(contact);
        if (contact.getClientId() != null) {
            ClientEntity clientEntity = jpaClientRepository.findById(contact.getClientId()).orElse(null);
            entity.setClient(clientEntity);
        }
        ContactEntity saved = jpaContactRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<Contact> findByClientId(Long clientId) {
        return jpaContactRepository.findByClientIdClient(clientId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Contact findById(Long id) {
        return jpaContactRepository.findById(id)
                .map(this::toDomain)
                .orElse(null);
    }

    @Override
    public void deleteById(Long id) {
        jpaContactRepository.deleteById(id);
    }

    @Override
    public void unsetPrimaryContactsForClient(Long clientId) {
        jpaContactRepository.unsetPrimaryContactsForClient(clientId);
    }

    private ContactEntity toEntity(Contact domain) {
        if (domain == null) return null;
        return ContactEntity.builder()
                .idContact(domain.getIdContact())
                .firstName(domain.getFirstName())
                .lastName(domain.getLastName())
                .position(domain.getPosition())
                .department(domain.getDepartment())
                .email(domain.getEmail())
                .phone(domain.getPhone())
                .mobile(domain.getMobile())
                .isPrimary(domain.isPrimary())
                .notes(domain.getNotes())
                .build();
    }

    private Contact toDomain(ContactEntity entity) {
        if (entity == null) return null;
        return new Contact(
                entity.getIdContact(),
                entity.getClient() != null ? entity.getClient().getIdClient() : null,
                entity.getFirstName(),
                entity.getLastName(),
                entity.getPosition(),
                entity.getDepartment(),
                entity.getEmail(),
                entity.getPhone(),
                entity.getMobile(),
                entity.getIsPrimary() != null ? entity.getIsPrimary() : false,
                entity.getNotes()
        );
    }
}
