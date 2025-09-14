package com.example.bankcards.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CardNumberGeneratorTest {

    @Test
    void testGenerateCardNumber() {
        String cardNumber = CardNumberGenerator.generateCardNumber("4", 16);
        assertEquals(16, cardNumber.length());
        assertTrue(cardNumber.startsWith("4"));
        assertTrue(CardNumberValidator.isValidLuhn(cardNumber));
    }

    @Test
    void testGenerateVisaCard() {
        String visa = CardNumberGenerator.generateVisaCard();
        assertEquals(16, visa.length());
        assertTrue(visa.startsWith("4"));
        assertTrue(CardNumberValidator.isValidLuhn(visa));
    }

    @Test
    void testGenerateMasterCard() {
        String mastercard = CardNumberGenerator.generateMasterCard();
        assertEquals(16, mastercard.length());
        assertTrue(mastercard.startsWith("5"));
        char secondDigit = mastercard.charAt(1);
        assertTrue(secondDigit >= '1' && secondDigit <= '5');
        assertTrue(CardNumberValidator.isValidLuhn(mastercard));
    }

    @Test
    void testGenerateMirCard() {
        String mir = CardNumberGenerator.generateMirCard();
        assertEquals(16, mir.length());
        assertTrue(mir.startsWith("22"));
        assertTrue(CardNumberValidator.isValidLuhn(mir));

        // Проверяем, что это валидный Mir BIN
        String firstFour = mir.substring(0, 4);
        String[] validMirBins = {"2200", "2201", "2202", "2203", "2204", "2221", "2222", "2223"};
        boolean isValidBin = false;
        for (String bin : validMirBins) {
            if (firstFour.equals(bin)) {
                isValidBin = true;
                break;
            }
        }
        assertTrue(isValidBin, "Invalid Mir BIN: " + firstFour);
    }

    // Убираем тест для приватного метода calculateLuhnChecksum
    // Вместо этого тестируем через публичные методы
    @Test
    void testLuhnAlgorithmThroughPublicMethods() {
        // Тестируем алгоритм Луна через публичные методы
        String visa = CardNumberGenerator.generateVisaCard();
        assertTrue(CardNumberValidator.isValidLuhn(visa));

        String mastercard = CardNumberGenerator.generateMasterCard();
        assertTrue(CardNumberValidator.isValidLuhn(mastercard));

        String mir = CardNumberGenerator.generateMirCard();
        assertTrue(CardNumberValidator.isValidLuhn(mir));
    }
}