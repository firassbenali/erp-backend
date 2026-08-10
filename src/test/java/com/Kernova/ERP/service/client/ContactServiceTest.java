package com.Kernova.ERP.service.client;

import com.Kernova.ERP.domain.model.Contact;
import com.Kernova.ERP.domain.repository.ContactRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ContactService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ContactService — Unit Tests")
class ContactServiceTest {

    @Mock
    private ContactRepository contactRepository;

    @InjectMocks
    private ContactService contactService;

    private Contact sampleContact;

    @BeforeEach
    void setUp() {
        sampleContact = new Contact();
        sampleContact.setIdContact(1L);
        sampleContact.setClientId(42L);
        sampleContact.setFirstName("Mohamed");
        sampleContact.setLastName("Dupont");
        sampleContact.setEmail("m.dupont@techcorp.fr");
        sampleContact.setPrimary(false);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // addContact
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("addContact — doit attacher le clientId et sauvegarder")
    void addContact_shouldSetClientIdAndSave() {
        when(contactRepository.save(any(Contact.class))).thenAnswer(inv -> inv.getArgument(0));

        Contact input = new Contact();
        input.setFirstName("Alice");
        input.setLastName("Martin");

        Contact result = contactService.addContact(42L, input);

        assertThat(result.getClientId()).isEqualTo(42L);
        verify(contactRepository, times(1)).save(input);
    }

    @Test
    @DisplayName("addContact — doit désactiver les autres contacts principaux si isPrimary=true")
    void addContact_shouldUnsetOtherPrimaryWhenNewIsPrimary() {
        Contact primaryContact = new Contact();
        primaryContact.setClientId(42L);
        primaryContact.setPrimary(true);

        when(contactRepository.save(any(Contact.class))).thenAnswer(inv -> inv.getArgument(0));

        contactService.addContact(42L, primaryContact);

        verify(contactRepository, times(1)).unsetPrimaryContactsForClient(42L);
    }

    @Test
    @DisplayName("addContact — ne doit PAS appeler unsetPrimary si le contact n'est pas principal")
    void addContact_shouldNotUnsetPrimaryWhenNotPrimary() {
        sampleContact.setPrimary(false);
        when(contactRepository.save(any(Contact.class))).thenAnswer(inv -> inv.getArgument(0));

        contactService.addContact(42L, sampleContact);

        verify(contactRepository, never()).unsetPrimaryContactsForClient(any());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // getContactsByClientId
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getContactsByClientId — doit retourner la liste des contacts du client")
    void getContactsByClientId_shouldReturnList() {
        Contact c2 = new Contact();
        c2.setIdContact(2L);
        c2.setClientId(42L);
        c2.setFirstName("Sara");

        when(contactRepository.findByClientId(42L)).thenReturn(List.of(sampleContact, c2));

        List<Contact> result = contactService.getContactsByClientId(42L);

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Contact::getFirstName)
                .containsExactlyInAnyOrder("Mohamed", "Sara");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // updateContact
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("updateContact — doit mettre à jour les champs du contact")
    void updateContact_shouldUpdateFields() {
        when(contactRepository.findById(1L)).thenReturn(sampleContact);
        when(contactRepository.save(any(Contact.class))).thenAnswer(inv -> inv.getArgument(0));

        Contact updatedData = new Contact();
        updatedData.setFirstName("Mohamed Ali");
        updatedData.setLastName("Ben Salah");
        updatedData.setPosition("CTO");
        updatedData.setDepartment("Tech");
        updatedData.setEmail("ali@techcorp.fr");
        updatedData.setPhone("+216 20 000 000");
        updatedData.setMobile("+216 55 000 000");
        updatedData.setNotes("VIP client");
        updatedData.setPrimary(false);

        Contact result = contactService.updateContact(1L, updatedData);

        assertThat(result.getFirstName()).isEqualTo("Mohamed Ali");
        assertThat(result.getPosition()).isEqualTo("CTO");
        assertThat(result.getEmail()).isEqualTo("ali@techcorp.fr");
    }

    @Test
    @DisplayName("updateContact — doit appeler unsetPrimary quand on passe le contact à primary")
    void updateContact_shouldUnsetPrimaryWhenBecomingPrimary() {
        sampleContact.setPrimary(false);
        when(contactRepository.findById(1L)).thenReturn(sampleContact);
        when(contactRepository.save(any(Contact.class))).thenAnswer(inv -> inv.getArgument(0));

        Contact updatedData = new Contact();
        updatedData.setPrimary(true); // Passer à principal

        contactService.updateContact(1L, updatedData);

        verify(contactRepository, times(1)).unsetPrimaryContactsForClient(42L);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // setPrimaryContact
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("setPrimaryContact — doit désactiver les autres et marquer celui-ci principal")
    void setPrimaryContact_shouldUnsetOthersAndSetPrimary() {
        when(contactRepository.findById(1L)).thenReturn(sampleContact);
        when(contactRepository.save(any(Contact.class))).thenAnswer(inv -> inv.getArgument(0));

        Contact result = contactService.setPrimaryContact(42L, 1L);

        verify(contactRepository, times(1)).unsetPrimaryContactsForClient(42L);
        assertThat(result.isPrimary()).isTrue();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // deleteContact
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteContact — doit appeler deleteById si contact existant")
    void deleteContact_shouldCallDelete() {
        when(contactRepository.findById(1L)).thenReturn(sampleContact);

        contactService.deleteContact(1L);

        verify(contactRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("deleteContact — doit lever une exception si contact introuvable")
    void deleteContact_shouldThrowIfNotFound() {
        when(contactRepository.findById(99L)).thenReturn(null);

        assertThatThrownBy(() -> contactService.deleteContact(99L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("99");

        verify(contactRepository, never()).deleteById(any());
    }
}
