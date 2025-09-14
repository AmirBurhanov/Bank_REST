package com.example.bankcards.util;

import java.security.SecureRandom;

public class CvvGenerator {

    private static final SecureRandom random = new SecureRandom();

    private CvvGenerator() {
        // Utility class
    }

    /**
     * Генерирует 3-значный CVV код
     */
    public static String generateCvv() {
        return generateNumericString(3);
    }

    /**
     * Генерирует 4-значный CVV код (для American Express)
     */
    public static String generateAmexCvv() {
        return generateNumericString(4);
    }

    /**
     * Генерирует CVV код указанной длины
     */
    public static String generateCvv(int length) {
        if (length < 3 || length > 4) {
            throw new IllegalArgumentException("CVV length must be 3 or 4");
        }
        return generateNumericString(length);
    }

    private static String generateNumericString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}