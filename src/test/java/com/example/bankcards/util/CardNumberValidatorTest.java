package com.example.bankcards.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CardNumberValidatorTest {

    @Test
    void testIsValidLuhn_ValidNumbers() {
        assertTrue(CardNumberValidator.isValidLuhn("4111111111111111")); // Visa
        assertTrue(CardNumberValidator.isValidLuhn("5555555555554444")); // MasterCard
        assertTrue(CardNumberValidator.isValidLuhn("378282246310005"));  // Amex
        assertTrue(CardNumberValidator.isValidLuhn("6011111111111117")); // Discover
    }

    @Test
    void testIsValidLuhn_InvalidNumbers() {
        assertFalse(CardNumberValidator.isValidLuhn("4111111111111112"));
        assertFalse(CardNumberValidator.isValidLuhn("1234567890123456"));
        assertFalse(CardNumberValidator.isValidLuhn(""));
        assertFalse(CardNumberValidator.isValidLuhn(null));
        assertFalse(CardNumberValidator.isValidLuhn("abc"));
        assertFalse(CardNumberValidator.isValidLuhn("4111 1111 1111 1112"));
    }

    @Test
    void testDetectCardType() {
        assertEquals("VISA", CardNumberValidator.detectCardType("4111111111111111"));
        assertEquals("MASTERCARD", CardNumberValidator.detectCardType("5555555555554444"));
        assertEquals("MIR", CardNumberValidator.detectCardType("2200000000000000"));
        assertEquals("AMEX", CardNumberValidator.detectCardType("378282246310005"));
        assertEquals("UNKNOWN", CardNumberValidator.detectCardType("123456"));
        assertEquals("UNKNOWN", CardNumberValidator.detectCardType(null));
    }

    @Test
    void testFormatCardNumber() {
        assertEquals("4111 1111 1111 1111", CardNumberValidator.formatCardNumber("4111111111111111"));
        assertEquals("4111 1111 1111 1111", CardNumberValidator.formatCardNumber("4111 1111 1111 1111"));
        assertEquals("1234 5678", CardNumberValidator.formatCardNumber("12345678"));
        assertNull(CardNumberValidator.formatCardNumber(null));
    }
}
