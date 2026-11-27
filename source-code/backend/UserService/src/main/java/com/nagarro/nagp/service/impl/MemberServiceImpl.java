package com.nagarro.nagp.service.impl;

import com.nagarro.nagp.config.UserPrincipal;
import com.nagarro.nagp.dto.MemberLookupRequest;
import com.nagarro.nagp.dto.MemberNameResponse;
import com.nagarro.nagp.dto.MemberRequest;
import com.nagarro.nagp.dto.MemberResponse;
import com.nagarro.nagp.entity.Tenant;
import com.nagarro.nagp.entity.User;
import com.nagarro.nagp.repository.TenantRepository;
import com.nagarro.nagp.repository.UserRepository;
import com.nagarro.nagp.service.MemberService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class MemberServiceImpl implements MemberService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;

    public MemberServiceImpl(
            UserRepository userRepository,
            TenantRepository tenantRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.tenantRepository = tenantRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public MemberResponse createMember(MemberRequest request, UserPrincipal principal) {

        if (!"OWNER".equals(principal.role())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only tenant owners can create members"
            );
        }

        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A user with this email already exists"
            );
        }

        Tenant tenant = tenantRepository.findById(principal.tenantId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Tenant not found"
                        )
                );

        User user = User.builder()
                .tenant(tenant)
                .fullName(request.fullName().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .role("MEMBER")
                .status("ACTIVE")
                .build();

        User savedUser = userRepository.save(user);

        return toResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MemberResponse> getMembers(UserPrincipal principal) {

        if (!"OWNER".equals(principal.role())) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.FORBIDDEN,
                    "Only tenant owners can view members"
            );
        }

        return userRepository
                .findAllByTenantTenantIdAndRoleOrderByCreatedAtDesc(
                        principal.tenantId(),
                        "MEMBER"
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MemberNameResponse> getMemberNames(
            MemberLookupRequest request,
            UserPrincipal principal) {

        return userRepository
                .findAllByTenantTenantIdAndUserIdIn(
                        principal.tenantId(),
                        request.userIds()
                )
                .stream()
                .map(user -> new MemberNameResponse(
                        user.getUserId(),
                        user.getFullName()
                ))
                .toList();
    }

    private MemberResponse toResponse(User user) {
        return new MemberResponse(
                user.getUserId(),
                user.getTenant().getTenantId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}
