package com.Kernova.ERP.service.auth;

import com.Kernova.ERP.domain.model.User;
import com.Kernova.ERP.domain.model.Role;
import com.Kernova.ERP.domain.model.Employee;
import com.Kernova.ERP.domain.model.Client;
import com.Kernova.ERP.domain.repository.RoleRepository;
import com.Kernova.ERP.domain.repository.UserRepository;
import com.Kernova.ERP.domain.repository.EmployeeRepository;
import com.Kernova.ERP.domain.repository.ClientRepository;
import com.Kernova.ERP.service.security.JwtService;
import com.Kernova.ERP.web.dto.request.LoginRequest;
import com.Kernova.ERP.web.dto.request.RegisterRequest;
import com.Kernova.ERP.web.dto.response.AuthResponse;
import com.Kernova.ERP.web.dto.response.UserResponse;
import com.Kernova.ERP.web.mapper.UserMapper;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            EmployeeRepository employeeRepository,
            ClientRepository clientRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            UserMapper userMapper) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.employeeRepository = employeeRepository;
        this.clientRepository = clientRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
    }

    public AuthResponse login(LoginRequest request) {
        if (request == null || request.getEmail() == null || request.getPassword() == null) {
            throw new BadCredentialsException("Invalid email or password");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new BadCredentialsException("User account is not active");
        }

        String token = jwtService.generateToken(user);
        UserResponse userResponse = userMapper.toResponse(user);

        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getJwtExpiration(),
                userResponse
        );
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (request == null
                || request.getUsername() == null || request.getUsername().isBlank()
                || request.getEmail() == null || request.getEmail().isBlank()
                || request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("Username, email and password are required");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already in use: " + request.getEmail());
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setStatus("ACTIVE");
        user.setCreatedAt(LocalDateTime.now());

        String requestedRole = (request.getRole() != null && !request.getRole().isBlank())
                ? request.getRole().trim().toUpperCase()
                : "EMPLOYEE";

        Role userRole = roleRepository.findByName(requestedRole)
                .orElseGet(() -> {
                    Role newRole = new Role();
                    newRole.setName(requestedRole);
                    return roleRepository.save(newRole);
                });
        user.setRole(userRole);

        User saved = userRepository.save(user);

        // Auto-create Employee or Client entity if appropriate
        if ("EMPLOYEE".equalsIgnoreCase(requestedRole) || "ROLE_EMPLOYEE".equalsIgnoreCase(requestedRole)) {
            if (!employeeRepository.existsByUserId(saved.getId())) {
                Employee employee = new Employee();
                employee.setUser(saved);
                employee.setHireDate(LocalDate.now());
                employee.setAvailability("AVAILABLE");
                employeeRepository.save(employee);
            }
        } else if ("CLIENT".equalsIgnoreCase(requestedRole) || "ROLE_CLIENT".equalsIgnoreCase(requestedRole)) {
            if (!clientRepository.existsByEmail(saved.getEmail())) {
                Client client = new Client();
                client.setUserId(saved.getId());
                client.setEmail(saved.getEmail());
                client.setCompanyName(saved.getUsername());
                client.setReference("CLI-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                client.setCreatedAt(LocalDateTime.now());
                client.setUpdatedAt(LocalDateTime.now());
                clientRepository.save(client);
            }
        }

        String token = jwtService.generateToken(saved);
        UserResponse userResponse = userMapper.toResponse(saved);

        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getJwtExpiration(),
                userResponse
        );
    }
}
