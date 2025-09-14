package com.example.bankcards.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CurrencyConverterTest {

    @Test
    void testConvert() {
        BigDecimal result = CurrencyConverter.convert(BigDecimal.valueOf(100), "USD", "RUB");
        assertEquals(BigDecimal.valueOf(7550.00).setScale(2), result.setScale(2));
    }

    @Test
    void testConvert_SameCurrency() {
        BigDecimal result = CurrencyConverter.convert(BigDecimal.valueOf(100), "USD", "USD");
        assertEquals(BigDecimal.valueOf(100), result);
    }

    @Test
    void testConvert_UnavailableRate() {
        assertThrows(IllegalArgumentException.class, () -> {
            CurrencyConverter.convert(BigDecimal.valueOf(100), "JPY", "USD");
        });
    }

    @Test
    void testIsConversionAvailable() {
        assertTrue(CurrencyConverter.isConversionAvailable("USD", "RUB"));
        assertTrue(CurrencyConverter.isConversionAvailable("USD", "USD"));
        assertFalse(CurrencyConverter.isConversionAvailable("JPY", "USD"));
    }

    @Test
    void testUpdateExchangeRate() {
        CurrencyConverter.updateExchangeRate("USD", "GBP", BigDecimal.valueOf(0.75));
        assertTrue(CurrencyConverter.isConversionAvailable("USD", "GBP"));
        assertTrue(CurrencyConverter.isConversionAvailable("GBP", "USD"));
    }
}
