package com.Kernova.ERP.service.client;

import com.Kernova.ERP.domain.model.Contact;
import com.Kernova.ERP.domain.repository.ContactRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ContactService {

    private final ContactRepository contactRepository;

    public ContactService(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    @Transactional
    public Contact addContact(Long clientId, Contact contact) {
        contact.setClientId(clientId);
        if (contact.isPrimary()) {
            contactRepository.unsetPrimaryContactsForClient(clientId);
        }
        return contactRepository.save(contact);
    }

    public List<Contact> getContactsByClientId(Long clientId) {
        return contactRepository.findByClientId(clientId);
    }

    public Contact getContactById(Long id) {
        Contact contact = contactRepository.findById(id);
        if (contact == null) {
            throw new IllegalArgumentException("Contact not found with id: " + id);
        }
        return contact;
    }

    @Transactional
    public Contact updateContact(Long id, Contact updated) {
        Contact existing = getContactById(id);
        existing.setFirstName(updated.getFirstName());
        existing.setLastName(updated.getLastName());
        existing.setPosition(updated.getPosition());
        existing.setDepartment(updated.getDepartment());
        existing.setEmail(updated.getEmail());
        existing.setPhone(updated.getPhone());
        existing.setMobile(updated.getMobile());
        existing.setNotes(updated.getNotes());

        if (updated.isPrimary() && !existing.isPrimary()) {
            contactRepository.unsetPrimaryContactsForClient(existing.getClientId());
            existing.setPrimary(true);
        } else {
            existing.setPrimary(updated.isPrimary());
        }

        return contactRepository.save(existing);
    }

    @Transactional
    public Contact setPrimaryContact(Long clientId, Long contactId) {
        contactRepository.unsetPrimaryContactsForClient(clientId);
        Contact contact = getContactById(contactId);
        contact.setPrimary(true);
        return contactRepository.save(contact);
    }

    @Transactional
    public void deleteContact(Long id) {
        getContactById(id);
        contactRepository.deleteById(id);
    }
}
