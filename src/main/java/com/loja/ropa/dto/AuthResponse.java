package com.loja.ropa.dto;

import com.loja.ropa.model.UserRole;

import java.time.Instant;

public record AuthResponse(String token, String email, UserRole role, Instant expiresAt) {}
