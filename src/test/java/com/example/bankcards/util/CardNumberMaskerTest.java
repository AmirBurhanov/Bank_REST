package com.example.bankcards.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CardNumberMaskerTest {

    @Test
    void testMaskCardNumber() {
        assertEquals("123456******3456", CardNumberMasker.maskCardNumber("1234567890123456"));
        assertEquals("123456**9012", CardNumberMasker.maskCardNumber("123456789012"));
        assertEquals("12345678", CardNumberMasker.maskCardNumber("12345678")); // too short
        assertNull(CardNumberMasker.maskCardNumber(null));
    }

    @Test
    void testMaskCardNumberWithCustomChar() {
        assertEquals("123456XXXXXX3456", CardNumberMasker.maskCardNumber("1234567890123456", 'X'));
        assertEquals("123456##9012", CardNumberMasker.maskCardNumber("123456789012", '#'));
    }

    @Test
    void testFullyMaskCardNumber() {
        assertEquals("****************", CardNumberMasker.fullyMaskCardNumber("1234567890123456"));
        assertEquals("****", CardNumberMasker.fullyMaskCardNumber("1234"));
        assertNull(CardNumberMasker.fullyMaskCardNumber(null));
    }
}
