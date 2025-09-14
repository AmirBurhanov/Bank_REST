package com.example.bankcards.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ExpiryDateGeneratorTest {

    @Test
    void testGenerateExpiryDate() {
        LocalDate expiryDate = ExpiryDateGenerator.generateExpiryDate();
        assertTrue(expiryDate.isAfter(LocalDate.now().plusYears(2)));
        assertTrue(expiryDate.isBefore(LocalDate.now().plusYears(6)));
        assertEquals(1, expiryDate.getDayOfMonth());
    }

    @Test
    void testGenerateExpiryDateFormatted() {
        String formatted = ExpiryDateGenerator.generateExpiryDateFormatted();
        assertTrue(formatted.matches("\\d{2}/\\d{2}"));
    }

    @Test
    void testFormatExpiryDate() {
        LocalDate date = LocalDate.of(2025, 12, 1);
        assertEquals("12/25", ExpiryDateGenerator.formatExpiryDate(date));
    }

    @Test
    void testIsExpired() {
        LocalDate pastDate = LocalDate.now().minusMonths(1);
        LocalDate futureDate = LocalDate.now().plusMonths(1);

        assertTrue(ExpiryDateGenerator.isExpired(pastDate));
        assertFalse(ExpiryDateGenerator.isExpired(futureDate));
    }

    @Test
    void testParseExpiryDate() {
        LocalDate date = ExpiryDateGenerator.parseExpiryDate("12/25");
        assertEquals(2025, date.getYear());
        assertEquals(12, date.getMonthValue());
        assertEquals(1, date.getDayOfMonth());
    }
}
