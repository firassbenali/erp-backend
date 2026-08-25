package com.Kernova.ERP.web.mapper;

import com.Kernova.ERP.domain.model.User;
import com.Kernova.ERP.domain.model.Role;
import com.Kernova.ERP.persistance.entity.RoleEntity;
import com.Kernova.ERP.persistance.entity.UserEntity;
import com.Kernova.ERP.web.dto.request.CreateUserRequest;
import com.Kernova.ERP.web.dto.request.UpdateUserRequest;
import com.Kernova.ERP.web.dto.response.UserResponse;
import org.springframework.stereotype.Component;
@Component
public class UserMapper {

    public UserEntity toEntity(User user,RoleEntity role) {
        if (user == null) {
            return null;
        }

        UserEntity entity = new UserEntity();
        entity.setId(user.getId());
        entity.setEmail(user.getEmail());
        entity.setPassword(user.getPassword());
        entity.setUsername(user.getUsername());
        entity.setStatus(user.getStatus());
        entity.setCreatedAt(user.getCreatedAt());
        entity.setRole(role);
        return entity;


    }

    public Role toDomainRole(RoleEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Role(entity.getId(), entity.getName());

    }

    public RoleEntity toEntityRole(Role role) {
        if (role == null) {
            return null;
        }
        return new RoleEntity(role.getId(), role.getName());
    }

    public UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }
        String roleName = user.getRole() != null ? user.getRole().getName() : null;
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getStatus(),
                user.getCreatedAt(),
                roleName
        );

    }

    public User toDomain(CreateUserRequest request){
        if (request == null) {
            return null;
        }
        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());

        if (request.getRoleId() != null) {
            Role role = new Role();
            role.setId(request.getRoleId());
            user.setRole(role);
        }

        return user;
    }

    public User toDomain(UpdateUserRequest request){
        if (request == null) {
            return null;
        }
        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());

        if (request.getRoleId() != null) {
            Role role = new Role();
            role.setId(request.getRoleId());
            user.setRole(role);
        }

        return user;
    }

    public User toDomain(UserEntity entity) {
        if (entity == null) {
            return null;
        }
        User user = new User();

        user.setId(entity.getId());
        user.setUsername(entity.getUsername());
        user.setEmail(entity.getEmail());
        user.setPassword(entity.getPassword());
        user.setStatus(entity.getStatus());
        user.setCreatedAt(entity.getCreatedAt());

        user.setRole(toDomainRole(entity.getRole()));

        return user;
    }
}
