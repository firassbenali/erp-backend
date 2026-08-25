package com.Kernova.ERP.service.user;

import com.Kernova.ERP.domain.model.User;
import com.Kernova.ERP.domain.repository.RoleRepository;
import com.Kernova.ERP.domain.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.time.LocalDateTime;

@Service
public class UserService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final RoleRepository roleRepository;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
    }

    public User createUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email already in use: " + user.getEmail());
        }

        if (user.getRole() != null && user.getRole().getId() != 0) {
            user.setRole(roleRepository.findById(user.getRole().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Role not found with ID: " + user.getRole().getId())));
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus("ACTIVE");
        user.setCreatedAt(LocalDateTime.now());

        return userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));
    }

    public User updateUser(Long id, User updatedUser) {
        User existing = getUserById(id);

        if (updatedUser.getEmail() != null && !updatedUser.getEmail().equals(existing.getEmail())) {
            if (userRepository.existsByEmail(updatedUser.getEmail())) {
                throw new IllegalArgumentException("Email already in use: " + updatedUser.getEmail());
            }
            existing.setEmail(updatedUser.getEmail());
        }

        if (updatedUser.getUsername() != null && !updatedUser.getUsername().isBlank()) {
            existing.setUsername(updatedUser.getUsername());
        }

        if (updatedUser.getPassword() != null && !updatedUser.getPassword().isBlank()) {
            existing.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
        }

        if (updatedUser.getRole() != null && updatedUser.getRole().getId() != 0) {
            existing.setRole(roleRepository.findById(updatedUser.getRole().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Role not found with ID: " + updatedUser.getRole().getId())));
        }

        return userRepository.save(existing);
    }
    public void deleteUser(Long id) {
        User existing = getUserById(id);
        userRepository.deleteById(existing.getId());
    }
    public User changeStatus(Long id, String newStatus) {
        User existing = getUserById(id);
        existing.setStatus(newStatus);
        return userRepository.save(existing);

    }


}
