package com.loja.ropa.config;

import com.loja.ropa.model.AppUser;
import com.loja.ropa.model.UserRole;
import com.loja.ropa.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BootstrapEmployeeInitializerTest {
    @Mock private AppUserRepository users;
    @Mock private PasswordEncoder passwordEncoder;

    private final BootstrapEmployeeInitializer initializer = new BootstrapEmployeeInitializer();
    private final ApplicationArguments args = new DefaultApplicationArguments();

    @Test
    void skipsBootstrapWhenBothValuesAreBlank() throws Exception {
        runner("", " ").run(args);

        verifyNoInteractions(users, passwordEncoder);
    }

    @Test
    void rejectsEmailWithoutPassword() {
        assertThrows(IllegalStateException.class, () -> runner("employee@example.com", "").run(args));
        verifyNoInteractions(users, passwordEncoder);
    }

    @Test
    void rejectsPasswordWithoutEmail() {
        assertThrows(IllegalStateException.class, () -> runner("", "password").run(args));
        verifyNoInteractions(users, passwordEncoder);
    }

    @Test
    void createsEmployeeWithNormalizedEmailAndEncodedPassword() throws Exception {
        when(users.existsByEmail("employee@example.com")).thenReturn(false);
        when(passwordEncoder.encode("new-password")).thenReturn("encoded-password");

        runner(" Employee@Example.com ", "new-password").run(args);

        ArgumentCaptor<AppUser> saved = ArgumentCaptor.forClass(AppUser.class);
        verify(users).save(saved.capture());
        assertEquals("employee@example.com", saved.getValue().getEmail());
        assertEquals("encoded-password", saved.getValue().getPasswordHash());
        assertEquals(UserRole.EMPLOYEE, saved.getValue().getRole());
    }

    @Test
    void doesNotReplaceAnExistingEmployee() throws Exception {
        when(users.existsByEmail("employee@example.com")).thenReturn(true);

        runner("employee@example.com", "new-password").run(args);

        verify(users, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }

    private ApplicationRunner runner(String email, String password) {
        return initializer.createBootstrapEmployee(users, passwordEncoder, email, password);
    }
}
