package com.example.bankcards.util;

public class CardNumberMasker {

    private CardNumberMasker() {
        // Utility class
    }

    /**
     * Маскирует номер карты, оставляя видимыми первые 6 и последние 4 цифры
     * Пример: 1234567890123456 -> 123456******3456
     */
    public static String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 10) {
            return cardNumber; // Не маскируем слишком короткие номера
        }

        String firstSix = cardNumber.substring(0, 6);
        String lastFour = cardNumber.substring(cardNumber.length() - 4);
        int maskLength = cardNumber.length() - 10;

        // Защита от отрицательной длины
        if (maskLength <= 0) {
            return firstSix + "****" + lastFour;
        }

        return firstSix + "*".repeat(maskLength) + lastFour;
    }

    /**
     * Маскирует номер карты с кастомным символом маскирования
     */
    public static String maskCardNumber(String cardNumber, char maskChar) {
        if (cardNumber == null || cardNumber.length() < 10) {
            return cardNumber; // Не маскируем слишком короткие номера
        }

        String firstSix = cardNumber.substring(0, 6);
        String lastFour = cardNumber.substring(cardNumber.length() - 4);
        int maskLength = cardNumber.length() - 10;

        // Защита от отрицательной длины
        if (maskLength <= 0) {
            return firstSix + String.valueOf(maskChar).repeat(4) + lastFour;
        }

        return firstSix + String.valueOf(maskChar).repeat(maskLength) + lastFour;
    }

    /**
     * Полностью маскирует номер карты для безопасного логирования
     */
    public static String fullyMaskCardNumber(String cardNumber) {
        if (cardNumber == null) {
            return null;
        }
        return "*".repeat(cardNumber.length());
    }
}