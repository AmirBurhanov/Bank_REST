package com.example.bankcards.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.security.SecureRandom;
import java.time.format.DateTimeParseException;

public class TransactionReferenceGenerator {

    private static final SecureRandom random = new SecureRandom();
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private TransactionReferenceGenerator() {
        // Utility class
    }

    /**
     * Генерирует уникальный reference для транзакции
     */
    public static String generateReference() {
        LocalDateTime now = LocalDateTime.now();
        String timestamp = now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String randomPart = generateRandomString(6);

        return "TXN" + timestamp + randomPart;
    }

    /**
     * Генерирует reference с префиксом
     */
    public static String generateReference(String prefix) {
        LocalDateTime now = LocalDateTime.now();
        String timestamp = now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String randomPart = generateRandomString(4);

        return prefix + timestamp + randomPart;
    }

    private static String generateRandomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return sb.toString();
    }

    /**
     * Валидирует формат reference
     */
    public static boolean isValidReference(String reference) {
        if (reference == null || reference.length() < 21) {
            return false;
        }

        // Проверяем, что все символы - это заглавные буквы или цифры
        for (char c : reference.toCharArray()) {
            if (!Character.isUpperCase(c) && !Character.isDigit(c)) {
                return false;
            }
        }

        return true;
    }
}