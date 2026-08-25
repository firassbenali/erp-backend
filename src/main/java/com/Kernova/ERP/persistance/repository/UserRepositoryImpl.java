package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.User;
import com.Kernova.ERP.domain.repository.UserRepository;
import com.Kernova.ERP.persistance.entity.RoleEntity;
import com.Kernova.ERP.persistance.entity.UserEntity;
import com.Kernova.ERP.web.mapper.UserMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class UserRepositoryImpl implements UserRepository {

    private final JpaUserRepository jpaUserRepository;
    private final UserMapper userMapper;

    public UserRepositoryImpl(JpaUserRepository jpaUserRepository, UserMapper userMapper) {
        this.jpaUserRepository = jpaUserRepository;
        this.userMapper = userMapper;
    }

    @Override
    public User save(User user) {

        RoleEntity roleEntity = user.getRole() != null ? userMapper.toEntityRole(user.getRole()) : null;
        UserEntity entity = userMapper.toEntity(user, roleEntity);

        UserEntity saved  = jpaUserRepository.save(entity);

        return userMapper.toDomain(saved);
    }

    @Override
    public Optional<User> findById(long id) {
        return jpaUserRepository.findById(id).map(userMapper::toDomain);

    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jpaUserRepository.findByEmail(email).map(userMapper::toDomain);
    }

    @Override
    public List<User> findAll() {
        return jpaUserRepository.findAll()
                .stream()
                .map(userMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(long id) {
        jpaUserRepository.deleteById(id);
    }


    @Override
    public boolean existsByEmail(String email) {
        return jpaUserRepository.existsByEmail(email);
    }


}



