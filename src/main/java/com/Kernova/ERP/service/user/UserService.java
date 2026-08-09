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
        if(userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email already in use: "+user.getEmail());
        }
        user.setStatus("ACTIVE");
        user.setCreatedAt(LocalDateTime.now());

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));
    }

    public User updateUser(Long id,User updatedUser){
        User existing = getUserById(id);

        existing.setUsername(updatedUser.getUsername());
        existing.setEmail(updatedUser.getEmail());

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
