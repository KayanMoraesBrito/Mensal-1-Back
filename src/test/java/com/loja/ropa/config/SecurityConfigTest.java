package com.loja.ropa.config;

import com.loja.ropa.model.AppUser;
import com.loja.ropa.model.UserRole;
import com.loja.ropa.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;

import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SecurityConfigTest {
    private final SecurityConfig config = new SecurityConfig();
    private final String secret = Base64.getEncoder().encodeToString(new byte[32]);

    @Test
    void passwordEncoderHashesAndVerifiesPassword() {
        PasswordEncoder encoder = config.passwordEncoder();
        String hash = encoder.encode("test-password");

        assertNotEquals("test-password", hash);
        assertTrue(encoder.matches("test-password", hash));
        assertFalse(encoder.matches("other-password", hash));
    }

    @Test
    void userDetailsServiceMapsTheUserRoleToAnAuthority() {
        AppUserRepository users = mock(AppUserRepository.class);
        when(users.findByEmail("employee@example.com"))
                .thenReturn(Optional.of(new AppUser("employee@example.com", "hash", UserRole.EMPLOYEE)));
        UserDetails details = config.userDetailsService(users).loadUserByUsername("employee@example.com");

        assertEquals("employee@example.com", details.getUsername());
        assertEquals("hash", details.getPassword());
        assertTrue(details.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_EMPLOYEE")));
    }

    @Test
    void userDetailsServiceRejectsUnknownEmail() {
        AppUserRepository users = mock(AppUserRepository.class);
        when(users.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> config.userDetailsService(users).loadUserByUsername("missing@example.com"));
    }

    @Test
    void jwtEncoderAndDecoderRoundTripRoleClaim() {
        JwtEncoder encoder = config.jwtEncoder(secret);
        JwtDecoder decoder = config.jwtDecoder(secret);
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("test-issuer")
                .subject("employee@example.com")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(120))
                .claim("role", "EMPLOYEE")
                .build();

        String value = encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        Jwt decoded = decoder.decode(value);

        assertEquals("employee@example.com", decoded.getSubject());
        assertEquals("EMPLOYEE", decoded.getClaimAsString("role"));
    }

    @Test
    void jwtAuthenticationConverterAddsRolePrefix() {
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "HS256")
                .subject("employee@example.com")
                .claim("role", "EMPLOYEE")
                .build();

        assertTrue(config.jwtAuthenticationConverter().convert(jwt).getAuthorities()
                .contains(new SimpleGrantedAuthority("ROLE_EMPLOYEE")));
    }

    @Test
    void jwtDecoderRejectsMissingShortAndMalformedSecrets() {
        assertThrows(IllegalStateException.class, () -> config.jwtDecoder(""));
        assertThrows(IllegalStateException.class,
                () -> config.jwtDecoder(Base64.getEncoder().encodeToString(new byte[16])));
        assertThrows(IllegalStateException.class, () -> config.jwtDecoder("!"));
    }
}
