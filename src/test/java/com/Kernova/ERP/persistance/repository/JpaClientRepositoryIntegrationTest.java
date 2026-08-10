package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.ClientEntity;
import com.Kernova.ERP.persistance.entity.ContactEntity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

/**
 * Integration tests for JpaClientRepository and JpaContactRepository.
 *
 * Uses @DataJpaTest with the real PostgreSQL database (profile "test").
 * Each test method starts in a transaction that is rolled back after completion
 * so the database stays clean.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.properties")
@DisplayName("JpaClientRepository — Integration Tests (PostgreSQL)")
class JpaClientRepositoryIntegrationTest {

    @Autowired
    private JpaClientRepository jpaClientRepository;

    @Autowired
    private JpaContactRepository jpaContactRepository;

    private ClientEntity savedClient;

    @BeforeEach
    void setUp() {
        // Insert a clean test client before each test
        ClientEntity client = ClientEntity.builder()
                .userId(1L)
                .companyName("TechCorp SAS")
                .email("test-integration@techcorp.fr")
                .sector("Informatique")
                .city("Paris")
                .country("France")
                .score(80)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        savedClient = jpaClientRepository.save(client);
    }

    @AfterEach
    void tearDown() {
        // @DataJpaTest rolls back by default but we explicitly clean up for safety
        jpaContactRepository.deleteAll();
        jpaClientRepository.deleteAll();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // save & findById
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("save — doit persister le client et lui attribuer un ID")
    void save_shouldPersistClientWithGeneratedId() {
        assertThat(savedClient.getIdClient()).isNotNull().isPositive();
        assertThat(savedClient.getCompanyName()).isEqualTo("TechCorp SAS");
    }

    @Test
    @DisplayName("findById — doit retrouver le client par son ID")
    void findById_shouldReturnPersistedClient() {
        Optional<ClientEntity> found = jpaClientRepository.findById(savedClient.getIdClient());

        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("test-integration@techcorp.fr");
        assertThat(found.get().getCity()).isEqualTo("Paris");
    }

    @Test
    @DisplayName("findById — doit retourner Optional.empty si inexistant")
    void findById_shouldReturnEmptyIfNotFound() {
        Optional<ClientEntity> found = jpaClientRepository.findById(-1L);

        assertThat(found).isEmpty();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // findByEmail / findByReference
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("findByEmail — doit retrouver le client par email")
    void findByEmail_shouldReturnClient() {
        Optional<ClientEntity> found = jpaClientRepository.findByEmail("test-integration@techcorp.fr");

        assertThat(found).isPresent();
        assertThat(found.get().getCompanyName()).isEqualTo("TechCorp SAS");
    }

    @Test
    @DisplayName("findByEmail — doit retourner Optional.empty pour un email inexistant")
    void findByEmail_shouldReturnEmptyForUnknownEmail() {
        Optional<ClientEntity> found = jpaClientRepository.findByEmail("nobody@nowhere.com");

        assertThat(found).isEmpty();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // existsByEmail
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("existsByEmail — doit retourner true pour un email existant")
    void existsByEmail_shouldReturnTrueWhenEmailExists() {
        boolean exists = jpaClientRepository.existsByEmail("test-integration@techcorp.fr");
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("existsByEmail — doit retourner false pour un email inexistant")
    void existsByEmail_shouldReturnFalseWhenEmailNotExists() {
        boolean exists = jpaClientRepository.existsByEmail("ghost@unknown.com");
        assertThat(exists).isFalse();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // findAll
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("findAll — doit retourner tous les clients persistés")
    void findAll_shouldReturnAllClients() {
        // Ajouter un deuxième client
        ClientEntity client2 = ClientEntity.builder()
                .companyName("DigitAl SARL")
                .email("test-integration2@digital.fr")
                .city("Tunis")
                .country("Tunisie")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        jpaClientRepository.save(client2);

        List<ClientEntity> all = jpaClientRepository.findAll();

        assertThat(all).hasSizeGreaterThanOrEqualTo(2);
        assertThat(all).extracting(ClientEntity::getEmail)
                .contains("test-integration@techcorp.fr", "test-integration2@digital.fr");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // searchClients (JPQL)
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("searchClients — doit trouver par nom de société (insensible à la casse)")
    void searchClients_shouldFindByCompanyNameCaseInsensitive() {
        List<ClientEntity> results = jpaClientRepository.searchClients("techcorp", null, null, null);

        assertThat(results).isNotEmpty();
        assertThat(results).extracting(ClientEntity::getCompanyName)
                .contains("TechCorp SAS");
    }

    @Test
    @DisplayName("searchClients — doit filtrer par secteur")
    void searchClients_shouldFilterBySector() {
        List<ClientEntity> results = jpaClientRepository.searchClients(null, "Informatique", null, null);

        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getSector()).isEqualToIgnoringCase("Informatique");
    }

    @Test
    @DisplayName("searchClients — doit filtrer par ville et pays")
    void searchClients_shouldFilterByCityAndCountry() {
        List<ClientEntity> results = jpaClientRepository.searchClients(null, null, "Paris", "France");

        assertThat(results).isNotEmpty();
        assertThat(results).allMatch(c ->
                "paris".equalsIgnoreCase(c.getCity()) && "france".equalsIgnoreCase(c.getCountry())
        );
    }

    @Test
    @DisplayName("searchClients — doit retourner une liste vide si aucun résultat")
    void searchClients_shouldReturnEmptyWhenNoMatch() {
        List<ClientEntity> results = jpaClientRepository.searchClients("XYZNOTEXIST", null, null, null);

        assertThat(results).isEmpty();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // deleteById
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteById — doit supprimer le client de la base de données")
    void deleteById_shouldRemoveClient() {
        Long id = savedClient.getIdClient();

        jpaClientRepository.deleteById(id);

        Optional<ClientEntity> found = jpaClientRepository.findById(id);
        assertThat(found).isEmpty();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Contact — cascade et relation OneToMany
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Contact — doit être sauvegardé et lié au bon client")
    void contact_shouldBeSavedAndLinkedToClient() {
        ContactEntity contact = ContactEntity.builder()
                .client(savedClient)
                .firstName("Mohamed")
                .lastName("Dupont")
                .email("m.dupont@techcorp.fr")
                .isPrimary(true)
                .build();

        ContactEntity savedContact = jpaContactRepository.save(contact);

        assertThat(savedContact.getIdContact()).isNotNull();
        assertThat(savedContact.getClient().getIdClient()).isEqualTo(savedClient.getIdClient());
        assertThat(savedContact.getIsPrimary()).isTrue();
    }

    @Test
    @DisplayName("Contact — findByClientIdClient doit retourner les contacts du client")
    void contact_findByClientIdClient_shouldReturnContacts() {
        ContactEntity c1 = ContactEntity.builder()
                .client(savedClient)
                .firstName("Alice")
                .lastName("Martin")
                .isPrimary(true)
                .build();
        ContactEntity c2 = ContactEntity.builder()
                .client(savedClient)
                .firstName("Bob")
                .lastName("Dupont")
                .isPrimary(false)
                .build();
        jpaContactRepository.save(c1);
        jpaContactRepository.save(c2);

        List<ContactEntity> contacts = jpaContactRepository.findByClientIdClient(savedClient.getIdClient());

        assertThat(contacts).hasSize(2);
        assertThat(contacts).extracting(ContactEntity::getFirstName)
                .containsExactlyInAnyOrder("Alice", "Bob");
    }

    @Test
    @DisplayName("Contact — unsetPrimaryContactsForClient doit mettre tous les isPrimary à false")
    void contact_unsetPrimary_shouldSetAllToFalse() {
        ContactEntity c1 = ContactEntity.builder()
                .client(savedClient).firstName("Alice").isPrimary(true).build();
        ContactEntity c2 = ContactEntity.builder()
                .client(savedClient).firstName("Bob").isPrimary(true).build();
        jpaContactRepository.save(c1);
        jpaContactRepository.save(c2);

        jpaContactRepository.unsetPrimaryContactsForClient(savedClient.getIdClient());
        // Flush changes to DB within the same transaction
        jpaContactRepository.flush();

        List<ContactEntity> contacts = jpaContactRepository.findByClientIdClient(savedClient.getIdClient());
        assertThat(contacts).allMatch(c -> Boolean.FALSE.equals(c.getIsPrimary()));
    }

    @Test
    @DisplayName("Contact — la suppression en cascade supprime les contacts avec le client")
    void client_deleteShouldCascadeToContacts() {
        ContactEntity contact = ContactEntity.builder()
                .client(savedClient)
                .firstName("Sara")
                .isPrimary(false)
                .build();
        savedClient.getContacts().add(contact);
        savedClient = jpaClientRepository.saveAndFlush(savedClient);

        Long clientId = savedClient.getIdClient();

        // Supprimer le client
        jpaClientRepository.delete(savedClient);
        jpaClientRepository.flush();

        // Les contacts doivent être supprimés en cascade
        List<ContactEntity> remainingContacts = jpaContactRepository.findByClientIdClient(clientId);
        assertThat(remainingContacts).isEmpty();
    }
}
