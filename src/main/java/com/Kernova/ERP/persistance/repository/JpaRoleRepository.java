package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.RoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaRoleRepository
        extends JpaRepository<RoleEntity, Long> {
}