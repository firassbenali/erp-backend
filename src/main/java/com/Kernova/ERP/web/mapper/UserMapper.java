package com.Kernova.ERP.web.mapper;

import com.Kernova.ERP.domain.model.User;
import com.Kernova.ERP.domain.model.Role;
import com.Kernova.ERP.persistance.entity.RoleEntity;
import com.Kernova.ERP.persistance.entity.UserEntity;
import com.Kernova.ERP.web.dto.UserDto;
import org.springframework.stereotype.Component;
@Component
public class UserMapper {

    public User toDomain(UserEntity entity) {
        if (entity == null) {
            return null;
        }
        User user = new User();
        user.setEmail(entity.getEmail());
        user.setPassword(entity.getPassword());
        user.setId(entity.getId());
        user.setUsername(entity.getUsername());
        user.setStatus(entity.getStatus());
        user.setCreatedAt(entity.getCreatedAt());
        return user;
    }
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

    public UserDto toDto(User user) {
        if (user == null) {
            return null;
        }
        return new UserDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getStatus(),
                user.getCreatedAt()
        );

    }

    public User toDomainFromDto(UserDto dto){
        if (dto == null) {
            return null;
        }
        User user = new User();
        user.setId(dto.getId());
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setStatus(dto.getStatus());
        user.setCreatedAt(dto.getCreatedAt());
        return user;
    }

}
