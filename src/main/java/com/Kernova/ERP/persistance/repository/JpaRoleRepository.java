package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.RoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JpaRoleRepository
        extends JpaRepository<RoleEntity, Long> {

    Optional<RoleEntity> findByName(String name);
}