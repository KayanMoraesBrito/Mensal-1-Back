package com.loja.ropa.dto;

import com.loja.ropa.model.UserRole;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class AuthDtoTest {
    @Test
    void exposesLoginRequestFields() {
        AuthLoginRequest request = new AuthLoginRequest("user@example.com", "password");

        assertEquals("user@example.com", request.email());
        assertEquals("password", request.password());
    }

    @Test
    void exposesRegistrationRequestFields() {
        AuthRegisterRequest request = new AuthRegisterRequest("user@example.com", "password");

        assertEquals("user@example.com", request.email());
        assertEquals("password", request.password());
    }

    @Test
    void exposesAuthenticationResponseFields() {
        Instant expiresAt = Instant.parse("2030-01-01T00:00:00Z");
        AuthResponse response = new AuthResponse("token", "user@example.com", UserRole.EMPLOYEE, expiresAt);

        assertEquals("token", response.token());
        assertEquals("user@example.com", response.email());
        assertEquals(UserRole.EMPLOYEE, response.role());
        assertEquals(expiresAt, response.expiresAt());
        assertEquals(response, new AuthResponse("token", "user@example.com", UserRole.EMPLOYEE, expiresAt));
    }
}
