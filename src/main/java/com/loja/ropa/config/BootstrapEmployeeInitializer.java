package com.loja.ropa.config;

import com.loja.ropa.model.AppUser;
import com.loja.ropa.model.UserRole;
import com.loja.ropa.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;

@Configuration
public class BootstrapEmployeeInitializer {
    @Bean
    ApplicationRunner createBootstrapEmployee(
            AppUserRepository users,
            PasswordEncoder passwordEncoder,
            @Value("${app.bootstrap.employee-email:}") String email,
            @Value("${app.bootstrap.employee-password:}") String password) {
        return args -> {
            boolean hasEmail = StringUtils.hasText(email);
            boolean hasPassword = StringUtils.hasText(password);
            if (hasEmail != hasPassword) {
                throw new IllegalStateException("Para criar o funcionário inicial, defina BOOTSTRAP_EMPLOYEE_EMAIL e BOOTSTRAP_EMPLOYEE_PASSWORD juntas.");
            }
            if (!hasEmail) return;

            String normalizedEmail = email.trim().toLowerCase(java.util.Locale.ROOT);
            if (!users.existsByEmail(normalizedEmail)) {
                users.save(new AppUser(normalizedEmail, passwordEncoder.encode(password), UserRole.EMPLOYEE));
            }
        };
    }
}
