package com.example.bankcards.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordGeneratorTest {

    @Test
    void testGenerateTemporaryPassword() {
        String password = PasswordGenerator.generateTemporaryPassword(8);
        assertEquals(8, password.length());
        assertTrue(password.matches(".*[A-Z].*")); // at least one uppercase
        assertTrue(password.matches(".*[a-z].*")); // at least one lowercase
        assertTrue(password.matches(".*\\d.*"));   // at least one digit
        assertTrue(password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{}|;:,.<>?].*")); // at least one special char
    }

    @Test
    void testGenerateTemporaryPassword_InvalidLength() {
        assertThrows(IllegalArgumentException.class, () -> {
            PasswordGenerator.generateTemporaryPassword(7);
        });
    }

    @Test
    void testGeneratePin() {
        String pin = PasswordGenerator.generatePin();
        assertEquals(4, pin.length());
        assertTrue(pin.matches("\\d{4}"));
        assertTrue(Integer.parseInt(pin) >= 0 && Integer.parseInt(pin) <= 9999);
    }
}
