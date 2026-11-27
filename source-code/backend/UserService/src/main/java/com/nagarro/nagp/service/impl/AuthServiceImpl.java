package com.nagarro.nagp.service.impl;

import com.nagarro.nagp.dto.LoginRequest;
import com.nagarro.nagp.dto.LoginResponse;
import com.nagarro.nagp.dto.RegisterRequest;
import com.nagarro.nagp.dto.RegisterResponse;
import com.nagarro.nagp.entity.Tenant;
import com.nagarro.nagp.entity.User;
import com.nagarro.nagp.jwt.JwtUtils;
import com.nagarro.nagp.repository.TenantRepository;
import com.nagarro.nagp.repository.UserRepository;
import com.nagarro.nagp.service.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Locale;

@Service
public class AuthServiceImpl implements AuthService {

    private final TenantRepository tenantRepository;

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtUtils jwtService;

    public AuthServiceImpl(
            TenantRepository tenantRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtUtils jwtService) {

        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public LoginResponse login(LoginRequest request) {

        if (request == null ||
                request.email() == null ||
                request.email().isBlank() ||
                request.password() == null ||
                request.password().isBlank()) {
            throw new IllegalArgumentException("Email and password are required");
        }

        String email = request.email().trim().toLowerCase();

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new IllegalArgumentException("User account is inactive");
        }

        String token = jwtService.generateToken(
                user.getUserId(),
                user.getTenant().getTenantId(),
                user.getEmail(),
                user.getRole(),
                user.getFullName()
        );

        return new LoginResponse(
                token,
                "Bearer",
                jwtService.getExpirationMs() / 1000,
                user.getUserId(),
                user.getTenant().getTenantId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole()
        );
    }

    @Override
    public RegisterResponse register(RegisterRequest request) {

        validateRequest(request);

        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        String slug = request.getTenantSlug().trim().toLowerCase(Locale.ROOT);

        if (tenantRepository.existsBySlugIgnoreCase(slug)) {
            throw new IllegalArgumentException("Tenant slug is already registered");
        }

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email is already registered");
        }

        Tenant tenant = Tenant.builder()
                .name(request.getOrganizationName().trim())
                .slug(slug)
                .status("ACTIVE")
                .createdAt(Instant.now())
                .build();

        tenant = tenantRepository.save(tenant);

        User user = User.builder()
                .tenant(tenant)
                .fullName(request.getFullName().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role("OWNER")
                .status("ACTIVE")
                .createdAt(Instant.now())
                .build();

        user = userRepository.save(user);

        return new RegisterResponse(
                tenant.getTenantId(),
                tenant.getName(),
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                "Registration successful"
        );
    }

    private void validateRequest(RegisterRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }
        requireText(request.getOrganizationName(), "Organization name");
        requireText(request.getTenantSlug(), "Tenant slug");
        requireText(request.getFullName(), "Full name");
        requireText(request.getEmail(), "Email");

        if (!request.getEmail().trim().matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException("Invalid email address");
        }

        if (request.getPassword().length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters");
        }

        if (!request.getTenantSlug().trim().matches(
                "^[a-zA-Z0-9-]+$")) {
            throw new IllegalArgumentException(
                    "Tenant slug can contain only letters, numbers and hyphens");
        }
    }

    private void requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
    }
}
