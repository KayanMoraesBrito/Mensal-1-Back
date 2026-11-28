package com.loja.ropa.controller;

import com.loja.ropa.dto.AuthLoginRequest;
import com.loja.ropa.dto.AuthRegisterRequest;
import com.loja.ropa.dto.AuthResponse;
import com.loja.ropa.model.UserRole;
import com.loja.ropa.service.AuthenticationService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthControllerTest {
    private final AuthenticationService service = mock(AuthenticationService.class);
    private final AuthController controller = new AuthController(service);

    @Test
    void loginDelegatesToAuthenticationService() {
        AuthLoginRequest request = new AuthLoginRequest("user@example.com", "password");
        AuthResponse expected = response(UserRole.CUSTOMER);
        when(service.login(request)).thenReturn(expected);

        assertEquals(expected, controller.login(request));
    }

    @Test
    void registerReturnsCreatedAndDelegatesToService() {
        AuthRegisterRequest request = new AuthRegisterRequest("user@example.com", "password");
        AuthResponse expected = response(UserRole.CUSTOMER);
        when(service.register(request)).thenReturn(expected);

        var result = controller.register(request);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(expected, result.getBody());
    }

    private AuthResponse response(UserRole role) {
        return new AuthResponse("token", "user@example.com", role, Instant.parse("2030-01-01T00:00:00Z"));
    }
}
