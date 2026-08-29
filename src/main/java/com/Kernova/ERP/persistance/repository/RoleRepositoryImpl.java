package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.Role;
import com.Kernova.ERP.domain.repository.RoleRepository;
import com.Kernova.ERP.web.mapper.UserMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class RoleRepositoryImpl implements RoleRepository {

    private final JpaRoleRepository jpaRoleRepository;
    private final UserMapper userMapper;

    public RoleRepositoryImpl(
            JpaRoleRepository jpaRoleRepository,
            UserMapper userMapper) {

        this.jpaRoleRepository = jpaRoleRepository;
        this.userMapper = userMapper;
    }

    @Override
    public Optional<Role> findById(long id) {

        return jpaRoleRepository
                .findById(id)
                .map(userMapper::toDomainRole);
    }

    @Override
    public Optional<Role> findByName(String name) {

        return jpaRoleRepository
                .findByName(name)
                .map(userMapper::toDomainRole);
    }

    @Override
    public Role save(Role role) {
        var entity = userMapper.toEntityRole(role);
        var saved = jpaRoleRepository.save(entity);
        return userMapper.toDomainRole(saved);
    }
}