package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.Contact;
import java.util.List;

public interface ContactRepository {
    Contact save(Contact contact);
    List<Contact> findByClientId(Long clientId);
    Contact findById(Long id);
    void deleteById(Long id);
    void unsetPrimaryContactsForClient(Long clientId);
}
