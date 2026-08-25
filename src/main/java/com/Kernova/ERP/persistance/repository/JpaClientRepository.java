package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.ClientEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface JpaClientRepository extends JpaRepository<ClientEntity, Long> {
    Optional<ClientEntity> findByReference(String reference);
    Optional<ClientEntity> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByReference(String reference);

    @Query("SELECT c FROM ClientEntity c WHERE " +
           "(CAST(:query AS string) IS NULL OR LOWER(c.companyName) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR LOWER(c.reference) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR LOWER(c.email) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%'))) AND " +
           "(CAST(:sector AS string) IS NULL OR LOWER(c.sector) = LOWER(CAST(:sector AS string))) AND " +
           "(CAST(:city AS string) IS NULL OR LOWER(c.city) = LOWER(CAST(:city AS string))) AND " +
           "(CAST(:country AS string) IS NULL OR LOWER(c.country) = LOWER(CAST(:country AS string)))")
    List<ClientEntity> searchClients(@Param("query") String query,
                                      @Param("sector") String sector,
                                      @Param("city") String city,
                                      @Param("country") String country);
}
