package com.Kernova.ERP.service.client;

import com.Kernova.ERP.domain.model.Client;
import com.Kernova.ERP.domain.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ClientService.
 * Uses Mockito to mock the repository — no database connection required.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ClientService — Unit Tests")
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private ClientService clientService;

    private Client sampleClient;

    @BeforeEach
    void setUp() {
        sampleClient = new Client();
        sampleClient.setIdClient(1L);
        sampleClient.setUserId(10L);
        sampleClient.setCompanyName("TechCorp SAS");
        sampleClient.setEmail("contact@techcorp.fr");
        sampleClient.setSector("Informatique");
        sampleClient.setCity("Paris");
        sampleClient.setCountry("France");
        sampleClient.setScore(80);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // createClient
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("createClient — doit générer une référence automatique si absente")
    void createClient_shouldAutoGenerateReference() {
        when(clientRepository.existsByEmail(anyString())).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        Client result = clientService.createClient(sampleClient);

        assertThat(result.getReference())
                .isNotBlank()
                .startsWith("CLI-")
                .hasSize(12); // "CLI-" (4) + 8 chars UUID
    }

    @Test
    @DisplayName("createClient — doit conserver la référence fournie")
    void createClient_shouldKeepProvidedReference() {
        sampleClient.setReference("CLI-CUSTOM01");
        when(clientRepository.existsByEmail(anyString())).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        Client result = clientService.createClient(sampleClient);

        assertThat(result.getReference()).isEqualTo("CLI-CUSTOM01");
    }

    @Test
    @DisplayName("createClient — doit définir createdAt et updatedAt")
    void createClient_shouldSetTimestamps() {
        when(clientRepository.existsByEmail(anyString())).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        LocalDateTime before = LocalDateTime.now().minusSeconds(1);
        Client result = clientService.createClient(sampleClient);
        LocalDateTime after = LocalDateTime.now().plusSeconds(1);

        assertThat(result.getCreatedAt()).isAfter(before).isBefore(after);
        assertThat(result.getUpdatedAt()).isAfter(before).isBefore(after);
    }

    @Test
    @DisplayName("createClient — doit lever une exception si email déjà existant")
    void createClient_shouldThrowIfEmailAlreadyExists() {
        when(clientRepository.existsByEmail("contact@techcorp.fr")).thenReturn(true);

        assertThatThrownBy(() -> clientService.createClient(sampleClient))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("contact@techcorp.fr");

        verify(clientRepository, never()).save(any());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // getClientById
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getClientById — doit retourner le client existant")
    void getClientById_shouldReturnClient() {
        when(clientRepository.findById(1L)).thenReturn(sampleClient);

        Client result = clientService.getClientById(1L);

        assertThat(result.getIdClient()).isEqualTo(1L);
        assertThat(result.getCompanyName()).isEqualTo("TechCorp SAS");
    }

    @Test
    @DisplayName("getClientById — doit lever une exception si client introuvable")
    void getClientById_shouldThrowIfNotFound() {
        when(clientRepository.findById(999L)).thenReturn(null);

        assertThatThrownBy(() -> clientService.getClientById(999L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("999");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // getAllClients
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getAllClients — doit retourner la liste complète")
    void getAllClients_shouldReturnList() {
        Client client2 = new Client();
        client2.setIdClient(2L);
        client2.setCompanyName("DigitAl SARL");

        when(clientRepository.findAll()).thenReturn(List.of(sampleClient, client2));

        List<Client> result = clientService.getAllClients();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Client::getCompanyName)
                .containsExactlyInAnyOrder("TechCorp SAS", "DigitAl SARL");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // updateClient
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("updateClient — doit mettre à jour les champs et updatedAt")
    void updateClient_shouldUpdateFieldsAndTimestamp() {
        when(clientRepository.findById(1L)).thenReturn(sampleClient);
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        Client updated = new Client();
        updated.setCompanyName("TechCorp International");
        updated.setEmail("new@techcorp.fr");
        updated.setCity("Lyon");
        updated.setCountry("France");
        updated.setScore(95);

        LocalDateTime before = LocalDateTime.now().minusSeconds(1);
        Client result = clientService.updateClient(1L, updated);
        LocalDateTime after = LocalDateTime.now().plusSeconds(1);

        assertThat(result.getCompanyName()).isEqualTo("TechCorp International");
        assertThat(result.getCity()).isEqualTo("Lyon");
        assertThat(result.getScore()).isEqualTo(95);
        assertThat(result.getUpdatedAt()).isAfter(before).isBefore(after);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // deleteClient
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteClient — doit appeler deleteById si client existant")
    void deleteClient_shouldCallDelete() {
        when(clientRepository.findById(1L)).thenReturn(sampleClient);

        clientService.deleteClient(1L);

        verify(clientRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("deleteClient — doit lever exception si client introuvable")
    void deleteClient_shouldThrowIfNotFound() {
        when(clientRepository.findById(99L)).thenReturn(null);

        assertThatThrownBy(() -> clientService.deleteClient(99L))
                .isInstanceOf(IllegalArgumentException.class);

        verify(clientRepository, never()).deleteById(any());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // searchClients
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("searchClients — doit déléguer la recherche au repository")
    void searchClients_shouldDelegateToRepository() {
        when(clientRepository.search("tech", "Informatique", "Paris", "France"))
                .thenReturn(List.of(sampleClient));

        List<Client> result = clientService.searchClients("tech", "Informatique", "Paris", "France");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCompanyName()).isEqualTo("TechCorp SAS");
        verify(clientRepository).search("tech", "Informatique", "Paris", "France");
    }
}
