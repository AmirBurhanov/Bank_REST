package com.example.bankcards.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.security.SecureRandom;

public class ExpiryDateGenerator {

    private static final SecureRandom random = new SecureRandom();

    private ExpiryDateGenerator() {
        // Utility class
    }

    /**
     * Генерирует дату expiration (текущая дата + 3-5 лет)
     */
    public static LocalDate generateExpiryDate() {
        int yearsToAdd = 3 + random.nextInt(3); // 3-5 лет
        return LocalDate.now().plusYears(yearsToAdd).withDayOfMonth(1);
    }

    /**
     * Генерирует дату expiration в формате MM/yy
     */
    public static String generateExpiryDateFormatted() {
        LocalDate expiryDate = generateExpiryDate();
        return formatExpiryDate(expiryDate);
    }

    /**
     * Форматирует дату в MM/yy
     */
    public static String formatExpiryDate(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("MM/yy"));
    }

    /**
     * Проверяет, не истекла ли дата карты
     */
    public static boolean isExpired(LocalDate expiryDate) {
        LocalDate firstDayOfExpiryMonth = expiryDate.withDayOfMonth(1);
        return LocalDate.now().isAfter(firstDayOfExpiryMonth);
    }

    /**
     * Парсит строку в формате MM/yy в LocalDate
     */
    public static LocalDate parseExpiryDate(String expiryDate) {
        String[] parts = expiryDate.split("/");
        int month = Integer.parseInt(parts[0]);
        int year = 2000 + Integer.parseInt(parts[1]); // Предполагаем 21 век

        return LocalDate.of(year, month, 1);
    }
}