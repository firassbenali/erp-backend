package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.Role;

import java.util.Optional;

public interface RoleRepository {

    Optional<Role> findById(long id);

    Optional<Role> findByName(String name);

    Role save(Role role);
}