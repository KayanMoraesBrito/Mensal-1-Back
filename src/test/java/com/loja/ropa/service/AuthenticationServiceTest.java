package com.loja.ropa.service;

import com.loja.ropa.dto.AuthLoginRequest;
import com.loja.ropa.dto.AuthRegisterRequest;
import com.loja.ropa.dto.AuthResponse;
import com.loja.ropa.model.AppUser;
import com.loja.ropa.model.UserRole;
import com.loja.ropa.repository.AppUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {
    @Mock private AppUserRepository users;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtEncoder jwtEncoder;

    private AuthenticationService service;

    @BeforeEach
    void setUp() {
        service = new AuthenticationService(users, passwordEncoder, authenticationManager, jwtEncoder, "test-issuer");
    }

    @Test
    void registerCreatesCustomerWithNormalizedEmailAndHashedPassword() {
        when(users.existsByEmail("customer@example.com")).thenReturn(false);
        when(passwordEncoder.encode("new-password")).thenReturn("hashed-password");
        when(users.save(any(AppUser.class))).thenAnswer(invocation -> invocation.getArgument(0));
        stubToken("customer@example.com", UserRole.CUSTOMER);

        AuthResponse response = service.register(new AuthRegisterRequest(" Customer@Example.com ", "new-password"));

        assertEquals("customer@example.com", response.email());
        assertEquals(UserRole.CUSTOMER, response.role());
        assertEquals("signed-token", response.token());
        assertTrue(response.expiresAt().isAfter(Instant.now()));
        ArgumentCaptor<AppUser> savedUser = ArgumentCaptor.forClass(AppUser.class);
        verify(users).save(savedUser.capture());
        assertEquals("customer@example.com", savedUser.getValue().getEmail());
        assertEquals("hashed-password", savedUser.getValue().getPasswordHash());
        assertEquals(UserRole.CUSTOMER, savedUser.getValue().getRole());
    }

    @Test
    void registerRejectsAnExistingEmail() {
        when(users.existsByEmail("customer@example.com")).thenReturn(true);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.register(new AuthRegisterRequest("customer@example.com", "new-password")));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(users, never()).save(any());
        verifyNoInteractions(jwtEncoder);
    }

    @Test
    void loginNormalizesEmailAndIssuesTheExistingUsersRole() {
        AppUser employee = new AppUser("employee@example.com", "hash", UserRole.EMPLOYEE);
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenReturn(UsernamePasswordAuthenticationToken.authenticated("employee@example.com", "", List.of()));
        when(users.findByEmail("employee@example.com")).thenReturn(Optional.of(employee));
        stubToken("employee@example.com", UserRole.EMPLOYEE);

        AuthResponse response = service.login(new AuthLoginRequest(" EMPLOYEE@Example.com ", "password"));

        assertEquals("employee@example.com", response.email());
        assertEquals(UserRole.EMPLOYEE, response.role());
        assertEquals("signed-token", response.token());
    }

    @Test
    void loginReturnsUnauthorizedForInvalidCredentials() {
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("invalid"));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.login(new AuthLoginRequest("customer@example.com", "wrong-password")));

        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
        verifyNoInteractions(jwtEncoder);
    }

    private void stubToken(String email, UserRole role) {
        when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenAnswer(invocation -> {
            JwtEncoderParameters parameters = invocation.getArgument(0);
            assertEquals("test-issuer", parameters.getClaims().getClaims().get("iss"));
            assertEquals(email, parameters.getClaims().getSubject());
            assertEquals(role.name(), parameters.getClaims().getClaimAsString("role"));
            return Jwt.withTokenValue("signed-token")
                    .header("alg", "HS256")
                    .subject(email)
                    .claim("role", role.name())
                    .issuedAt(Instant.now())
                    .expiresAt(Instant.now().plusSeconds(60))
                    .build();
        });
    }
}
