package com.axlero.dashboardbuilder.services;

import com.axlero.dashboardbuilder.dto.auth.AuthResponse;
import com.axlero.dashboardbuilder.dto.auth.LoginRequest;
import com.axlero.dashboardbuilder.dto.auth.RegisterRequest;
import com.axlero.dashboardbuilder.entities.User;
import com.axlero.dashboardbuilder.entities.enums.Role;
import com.axlero.dashboardbuilder.exceptions.DuplicateResourceException;
import com.axlero.dashboardbuilder.repositories.UserRepository;
import com.axlero.dashboardbuilder.security.JwtTokenProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("Should successfully register a new user")
    void testRegister_Success() {
        RegisterRequest request = new RegisterRequest("john_doe", "john@example.com", "secret123");

        when(userRepository.existsByUsername(request.username())).thenReturn(false);
        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("encodedPassword");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);
        when(jwtTokenProvider.generateToken(authentication)).thenReturn("jwt.token.mock");

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("jwt.token.mock", response.token());
        assertEquals("john_doe", response.username());
        assertEquals(Role.ROLE_USER.name(), response.role());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException if username already exists")
    void testRegister_DuplicateUsername_ThrowsException() {
        RegisterRequest request = new RegisterRequest("john_doe", "john@example.com", "secret123");

        when(userRepository.existsByUsername(request.username())).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should successfully login user and return JWT token")
    void testLogin_Success() {
        LoginRequest request = new LoginRequest("john_doe", "secret123");

        User mockUser = new User("john_doe", "john@example.com", "encodedPassword");
        mockUser.setRole(Role.ROLE_USER);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);
        when(authentication.getName()).thenReturn("john_doe");
        when(jwtTokenProvider.generateToken(authentication)).thenReturn("jwt.token.mock");
        when(userRepository.findByUsername("john_doe")).thenReturn(Optional.of(mockUser));

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("jwt.token.mock", response.token());
        assertEquals("john_doe", response.username());
    }
}

