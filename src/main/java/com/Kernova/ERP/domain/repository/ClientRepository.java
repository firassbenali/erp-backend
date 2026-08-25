package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.Client;
import java.util.List;

public interface ClientRepository {
    Client save(Client client);
    List<Client> findAll();
    Client findById(Long id);
    Client findByReference(String reference);
    Client findByEmail(String email);
    List<Client> search(String query, String sector, String city, String country);
    void deleteById(Long id);
    boolean existsByEmail(String email);
    boolean existsByReference(String reference);
}
