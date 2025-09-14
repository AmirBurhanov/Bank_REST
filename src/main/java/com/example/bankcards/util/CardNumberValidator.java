package com.example.bankcards.util;

public class CardNumberValidator {

    private CardNumberValidator() {
        // Utility class
    }

    /**
     * Проверяет номер карты по алгоритму Луна
     */
    public static boolean isValidLuhn(String cardNumber) {
        if (cardNumber == null || cardNumber.trim().isEmpty()) {
            return false;
        }

        String cleanedNumber = cardNumber.replaceAll("\\s+", "");

        if (!cleanedNumber.matches("\\d+")) {
            return false;
        }

        int sum = 0;
        boolean alternate = false;

        for (int i = cleanedNumber.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(cleanedNumber.charAt(i));

            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit = (digit % 10) + 1;
                }
            }

            sum += digit;
            alternate = !alternate;
        }

        return (sum % 10) == 0;
    }

    /**
     * Определяет тип карты по номеру (BIN)
     */
    public static String detectCardType(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 6) {
            return "UNKNOWN";
        }

        String firstSix = cardNumber.substring(0, 6);
        String firstFour = cardNumber.substring(0, 4);
        String firstTwo = cardNumber.substring(0, 2);
        String firstOne = cardNumber.substring(0, 1);

        // Visa
        if (firstOne.equals("4")) {
            return "VISA";
        }

        // MasterCard
        if (firstTwo.compareTo("51") >= 0 && firstTwo.compareTo("55") <= 0) {
            return "MASTERCARD";
        }
        if (firstFour.compareTo("2221") >= 0 && firstFour.compareTo("2720") <= 0) {
            return "MASTERCARD";
        }

        // Mir
        if (firstTwo.equals("22") || firstTwo.equals("23") ||
                firstTwo.equals("24") || firstTwo.equals("25") ||
                firstTwo.equals("26") || firstTwo.equals("27")) {
            return "MIR";
        }

        // American Express
        if (firstTwo.equals("34") || firstTwo.equals("37")) {
            return "AMEX";
        }

        return "UNKNOWN";
    }

    /**
     * Форматирует номер карты с пробелами (XXXX XXXX XXXX XXXX)
     */
    public static String formatCardNumber(String cardNumber) {
        if (cardNumber == null) {
            return null;
        }

        String cleaned = cardNumber.replaceAll("\\s+", "");
        StringBuilder formatted = new StringBuilder();

        for (int i = 0; i < cleaned.length(); i++) {
            if (i > 0 && i % 4 == 0) {
                formatted.append(" ");
            }
            formatted.append(cleaned.charAt(i));
        }

        return formatted.toString();
    }
}