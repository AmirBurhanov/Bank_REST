package com.example.bankcards.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TransactionReferenceGeneratorTest {

    @Test
    void testGenerateReference() {
        String reference = TransactionReferenceGenerator.generateReference();
        assertTrue(reference.startsWith("TXN"));
        assertEquals(23, reference.length()); // TXN + 14 timestamp + 6 random
        assertTrue(reference.matches("^TXN\\d{14}[A-Z0-9]{6}$"));
        assertTrue(TransactionReferenceGenerator.isValidReference(reference));
    }

    @Test
    void testGenerateReferenceWithPrefix() {
        String reference = TransactionReferenceGenerator.generateReference("REF");
        assertTrue(reference.startsWith("REF"));
        assertEquals(21, reference.length()); // REF + 14 timestamp + 4 random
        assertTrue(reference.matches("^REF\\d{14}[A-Z0-9]{4}$"));
        assertTrue(TransactionReferenceGenerator.isValidReference(reference));
    }

    @Test
    void testIsValidReference() {
        // Valid references
        assertTrue(TransactionReferenceGenerator.isValidReference("TXN20231201120000ABCDEF"));
        assertTrue(TransactionReferenceGenerator.isValidReference("REF20231201120000ABCD"));
        assertTrue(TransactionReferenceGenerator.isValidReference("ABC12345678901234567890"));

        // Invalid references
        String testRef1 = "TXN20231201120000abc";
        boolean result1 = TransactionReferenceGenerator.isValidReference(testRef1);
        System.out.println("Testing 1: " + testRef1 + " = " + result1);
        assertFalse(result1, "Should reject lowercase letters");

        String testRef2 = "TXN20231201120000"; // 18 символов - меньше минимальных 17
        boolean result2 = TransactionReferenceGenerator.isValidReference(testRef2);
        System.out.println("Testing 2: " + testRef2 + " = " + result2 + " (length: " + testRef2.length() + ")");
        assertFalse(result2, "Should reject too short reference");

        boolean result3 = TransactionReferenceGenerator.isValidReference(null);
        System.out.println("Testing 3: null = " + result3);
        assertFalse(result3, "Should reject null");

        String testRef4 = "TXN20231201120000AB!CD";
        boolean result4 = TransactionReferenceGenerator.isValidReference(testRef4);
        System.out.println("Testing 4: " + testRef4 + " = " + result4);
        assertFalse(result4, "Should reject special characters");

        String testRef5 = "";
        boolean result5 = TransactionReferenceGenerator.isValidReference(testRef5);
        System.out.println("Testing 5: '" + testRef5 + "' = " + result5);
        assertFalse(result5, "Should reject empty string");

        String testRef6 = "   ";
        boolean result6 = TransactionReferenceGenerator.isValidReference(testRef6);
        System.out.println("Testing 6: '" + testRef6 + "' = " + result6);
        assertFalse(result6, "Should reject spaces");

        String testRef7 = "txn20231201120000ABCDEF";
        boolean result7 = TransactionReferenceGenerator.isValidReference(testRef7);
        System.out.println("Testing 7: " + testRef7 + " = " + result7);
        assertFalse(result7, "Should reject lowercase prefix");

        // Добавим действительно короткие reference
        String testRef8 = "TXN20231201"; // 11 символов
        boolean result8 = TransactionReferenceGenerator.isValidReference(testRef8);
        System.out.println("Testing 8: " + testRef8 + " = " + result8 + " (length: " + testRef8.length() + ")");
        assertFalse(result8, "Should reject very short reference");

        String testRef9 = "ABC"; // 3 символа
        boolean result9 = TransactionReferenceGenerator.isValidReference(testRef9);
        System.out.println("Testing 9: " + testRef9 + " = " + result9 + " (length: " + testRef9.length() + ")");
        assertFalse(result9, "Should reject very short reference");
    }

}