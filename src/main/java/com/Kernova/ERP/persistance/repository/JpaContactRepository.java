package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.ContactEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JpaContactRepository extends JpaRepository<ContactEntity, Long> {
    List<ContactEntity> findByClientIdClient(Long clientId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE ContactEntity c SET c.isPrimary = false WHERE c.client.idClient = :clientId")
    void unsetPrimaryContactsForClient(@Param("clientId") Long clientId);
}
