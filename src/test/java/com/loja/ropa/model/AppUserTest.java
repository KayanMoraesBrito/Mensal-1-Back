package com.loja.ropa.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AppUserTest {
    @Test
    void exposesPersistedUserFieldsWithoutChangingThem() {
        AppUser user = new AppUser("customer@example.com", "hashed-password", UserRole.CUSTOMER);

        assertNull(user.getId());
        assertEquals("customer@example.com", user.getEmail());
        assertEquals("hashed-password", user.getPasswordHash());
        assertEquals(UserRole.CUSTOMER, user.getRole());
    }
}
