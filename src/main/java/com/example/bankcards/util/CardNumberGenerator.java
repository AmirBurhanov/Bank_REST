package com.example.bankcards.util;

import java.security.SecureRandom;

public class CardNumberGenerator {

    private static final SecureRandom random = new SecureRandom();

    private CardNumberGenerator() {
        // Utility class
    }

    /**
     * Генерирует валидный номер карты по алгоритму Луна
     */
    public static String generateCardNumber(String bin, int length) {
        if (bin == null || bin.length() >= length) {
            throw new IllegalArgumentException("BIN too long or length too short");
        }

        StringBuilder cardNumber = new StringBuilder(bin);
        int remainingLength = length - bin.length() - 1; // -1 для checksum

        // Генерируем случайные цифры
        for (int i = 0; i < remainingLength; i++) {
            cardNumber.append(random.nextInt(10));
        }

        // Добавляем checksum по алгоритму Луна
        String partialNumber = cardNumber.toString();
        int checksum = calculateLuhnChecksum(partialNumber);
        cardNumber.append(checksum);

        return cardNumber.toString();
    }

    /**
     * Генерирует Visa карту (16 цифр, начинается с 4)
     */
    public static String generateVisaCard() {
        return generateCardNumber("4", 16);
    }

    /**
     * Генерирует MasterCard (16 цифр, начинается с 5)
     */
    public static String generateMasterCard() {
        String bin = "5" + (random.nextInt(5) + 1); // 51-55
        return generateCardNumber(bin, 16);
    }

    /**
     * Генерирует Mir карту (16 цифр, начинается с 2)
     */
    public static String generateMirCard() {
        // Mir карты начинаются с 2200-2204, 2221-2720
        String[] mirBins = {"2200", "2201", "2202", "2203", "2204", "2221", "2222", "2223"};
        String bin = mirBins[random.nextInt(mirBins.length)];
        return generateCardNumber(bin, 16);
    }

    /**
     * Вычисляет контрольную сумму по алгоритму Луна
     */
    private static int calculateLuhnChecksum(String number) {
        int sum = 0;
        boolean alternate = true;

        for (int i = number.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(number.charAt(i));

            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit = (digit % 10) + 1;
                }
            }

            sum += digit;
            alternate = !alternate;
        }

        return (10 - (sum % 10)) % 10;
    }
}