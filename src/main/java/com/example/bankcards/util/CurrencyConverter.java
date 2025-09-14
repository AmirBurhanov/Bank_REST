package com.example.bankcards.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

public class CurrencyConverter {

    private static final Map<String, BigDecimal> exchangeRates = new HashMap<>();

    static {
        // Курсы валют (заглушка - в реальном приложении брать из внешнего API)
        exchangeRates.put("USD-RUB", BigDecimal.valueOf(75.50));
        exchangeRates.put("EUR-RUB", BigDecimal.valueOf(85.30));
        exchangeRates.put("USD-EUR", BigDecimal.valueOf(0.88));
        exchangeRates.put("RUB-USD", BigDecimal.valueOf(0.013));
        exchangeRates.put("RUB-EUR", BigDecimal.valueOf(0.012));
        exchangeRates.put("EUR-USD", BigDecimal.valueOf(1.14));
    }

    private CurrencyConverter() {
        // Utility class
    }

    /**
     * Конвертирует сумму из одной валюты в другую
     */
    public static BigDecimal convert(BigDecimal amount, String fromCurrency, String toCurrency) {
        if (fromCurrency.equals(toCurrency)) {
            return amount;
        }

        String rateKey = fromCurrency + "-" + toCurrency;
        BigDecimal rate = exchangeRates.get(rateKey);

        if (rate == null) {
            throw new IllegalArgumentException("Exchange rate not available for: " + rateKey);
        }

        return amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Проверяет, доступна ли конвертация между валютами
     */
    public static boolean isConversionAvailable(String fromCurrency, String toCurrency) {
        if (fromCurrency.equals(toCurrency)) {
            return true;
        }
        return exchangeRates.containsKey(fromCurrency + "-" + toCurrency);
    }

    /**
     * Добавляет или обновляет курс валют
     */
    public static void updateExchangeRate(String fromCurrency, String toCurrency, BigDecimal rate) {
        exchangeRates.put(fromCurrency + "-" + toCurrency, rate);
        // Добавляем обратный курс
        exchangeRates.put(toCurrency + "-" + fromCurrency, BigDecimal.ONE.divide(rate, 6, RoundingMode.HALF_UP));
    }
}