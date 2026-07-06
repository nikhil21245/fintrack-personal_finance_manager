package com.fintrack.auth_service.service;

import com.fintrack.auth_service.dto.request.LoginRequest;
import com.fintrack.auth_service.dto.request.RegisterRequest;
import com.fintrack.auth_service.dto.response.AuthResponse;
import com.fintrack.auth_service.dto.response.TokenValidationResponse;
import com.fintrack.auth_service.entity.RefreshToken;
import com.fintrack.auth_service.entity.Role;
import com.fintrack.auth_service.entity.User;
import com.fintrack.auth_service.entity.UserRole;
import com.fintrack.auth_service.repository.RoleRepository;
import com.fintrack.auth_service.repository.UserRepository;
import com.fintrack.auth_service.repository.UserRoleRepository;
import com.fintrack.auth_service.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;
    private final AuditLogService auditLogService;
    private final AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterRequest request, String ip) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .active(true)
                .build();
        user = userRepository.save(user);

        // Assign default ROLE_USER
        Role role = roleRepository.findByRoleName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("Default role not found"));
        userRoleRepository.save(UserRole.builder()
                .userId(user.getId())
                .roleId(role.getId())
                .build());

        auditLogService.log(user.getId(), "REGISTER", ip);

        String accessToken = jwtUtil.generateToken(user.getEmail(), user.getId(), "ROLE_USER");
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .userId(user.getId())
                .email(user.getEmail())
                .role("ROLE_USER")
                .build();
    }

    public AuthResponse login(LoginRequest request, String ip) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.isActive()) {
            throw new RuntimeException("Account is deactivated");
        }

        List<UserRole> userRoles = userRoleRepository.findByUserId(user.getId());
        String role = userRoles.isEmpty() ? "ROLE_USER" :
                roleRepository.findById(userRoles.get(0).getRoleId())
                        .map(Role::getRoleName).orElse("ROLE_USER");

        auditLogService.log(user.getId(), "LOGIN", ip);

        String accessToken = jwtUtil.generateToken(user.getEmail(), user.getId(), role);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .userId(user.getId())
                .email(user.getEmail())
                .role(role)
                .build();
    }

    public AuthResponse refreshToken(String token) {
        RefreshToken refreshToken = refreshTokenService.validateRefreshToken(token);
        User user = userRepository.findById(refreshToken.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String accessToken = jwtUtil.generateToken(user.getEmail(), user.getId(), "ROLE_USER");
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(token)
                .userId(user.getId())
                .email(user.getEmail())
                .build();
    }

    public void logout(Long userId, String ip) {
        refreshTokenService.revokeByUserId(userId);
        auditLogService.log(userId, "LOGOUT", ip);
    }

    public TokenValidationResponse validateToken(String token) {
        if (!jwtUtil.validateToken(token)) {
            return TokenValidationResponse.builder().valid(false).build();
        }
        return TokenValidationResponse.builder()
                .valid(true)
                .userId(jwtUtil.extractUserId(token))
                .email(jwtUtil.extractEmail(token))
                .role(jwtUtil.extractRole(token))
                .build();
    }
}