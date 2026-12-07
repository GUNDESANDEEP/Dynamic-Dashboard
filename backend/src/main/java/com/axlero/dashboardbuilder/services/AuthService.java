package com.axlero.dashboardbuilder.services;

import com.axlero.dashboardbuilder.dto.auth.AuthResponse;
import com.axlero.dashboardbuilder.dto.auth.LoginRequest;
import com.axlero.dashboardbuilder.dto.auth.RegisterRequest;
import com.axlero.dashboardbuilder.dto.auth.ResetPasswordRequest;
import com.axlero.dashboardbuilder.entities.User;
import com.axlero.dashboardbuilder.entities.enums.Role;
import com.axlero.dashboardbuilder.exceptions.BadRequestException;
import com.axlero.dashboardbuilder.exceptions.DuplicateResourceException;
import com.axlero.dashboardbuilder.exceptions.UnauthorizedException;
import com.axlero.dashboardbuilder.repositories.UserRepository;
import com.axlero.dashboardbuilder.security.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(AuthenticationManager authenticationManager,
                       UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider jwtTokenProvider) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String cleanUsername = request.username().trim();
        String cleanEmail = request.email().trim().toLowerCase();

        if (userRepository.existsByUsername(cleanUsername)) {
            throw new DuplicateResourceException("Username '" + cleanUsername + "' is already taken");
        }
        if (userRepository.existsByEmail(cleanEmail)) {
            throw new DuplicateResourceException("Email '" + cleanEmail + "' is already registered");
        }

        User user = new User();
        user.setUsername(cleanUsername);
        user.setEmail(cleanEmail);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.ROLE_USER);
        user.setActive(true);
        LocalDateTime now = LocalDateTime.now();
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        user.setLastLoginAt(now);

        userRepository.save(user);

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(cleanUsername, request.password())
        );

        String token = jwtTokenProvider.generateToken(authentication);

        return new AuthResponse(token, "Bearer", user.getUsername(), user.getRole().name());
    }

    public AuthResponse login(LoginRequest request) {
        String cleanIdentifier = request.username().trim();
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(cleanIdentifier, request.password())
        );

        String token = jwtTokenProvider.generateToken(authentication);
        String usernameOrEmail = authentication.getName();

        User user = userRepository.findByUsername(usernameOrEmail)
                .or(() -> userRepository.findByEmail(usernameOrEmail))
                .or(() -> userRepository.findByEmail(usernameOrEmail.toLowerCase()))
                .orElseThrow(() -> new RuntimeException("User not found after authentication"));

        user.setLastLoginAt(LocalDateTime.now());
        user.setPasswordResetRequested(false);
        user.setResetRequestedAt(null);
        userRepository.save(user);

        return new AuthResponse(token, "Bearer", user.getUsername(), user.getRole().name());
    }

    @Transactional
    public void requestPasswordReset(String usernameOrEmail) {
        if (usernameOrEmail == null || usernameOrEmail.isBlank()) {
            return;
        }
        String identifier = usernameOrEmail.trim();
        userRepository.findByUsername(identifier)
                .or(() -> userRepository.findByEmail(identifier))
                .ifPresent(user -> {
                    user.setPasswordResetRequested(true);
                    user.setResetRequestedAt(LocalDateTime.now());
                    userRepository.save(user);
                });
    }

    @Transactional
    public void resetPasswordSelfService(ResetPasswordRequest request) {
        User user = userRepository.findByUsername(request.username().trim())
                .orElseThrow(() -> new BadRequestException("Username and registered email do not match."));

        if (!user.getEmail().equalsIgnoreCase(request.email().trim())) {
            throw new BadRequestException("Username and registered email do not match.");
        }

        if (!user.isActive()) {
            throw new UnauthorizedException("Your account has been deactivated by an administrator. Please contact support.");
        }

        if (user.getRole() == Role.ROLE_ADMIN) {
            throw new BadRequestException("Administrator passwords cannot be reset from the public login screen.");
        }

        user.setPassword(passwordEncoder.encode(request.newPassword()));
        user.setPasswordResetRequested(false);
        user.setResetRequestedAt(null);
        userRepository.save(user);
    }
}
