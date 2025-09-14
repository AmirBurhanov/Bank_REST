package com.example.bankcards.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CvvGeneratorTest {

    @Test
    void testGenerateCvv() {
        String cvv = CvvGenerator.generateCvv();
        assertEquals(3, cvv.length());
        assertTrue(cvv.matches("\\d{3}"));
    }

    @Test
    void testGenerateAmexCvv() {
        String cvv = CvvGenerator.generateAmexCvv();
        assertEquals(4, cvv.length());
        assertTrue(cvv.matches("\\d{4}"));
    }

    @Test
    void testGenerateCvvWithLength() {
        String cvv3 = CvvGenerator.generateCvv(3);
        assertEquals(3, cvv3.length());

        String cvv4 = CvvGenerator.generateCvv(4);
        assertEquals(4, cvv4.length());
    }

    @Test
    void testGenerateCvv_InvalidLength() {
        assertThrows(IllegalArgumentException.class, () -> {
            CvvGenerator.generateCvv(2);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            CvvGenerator.generateCvv(5);
        });
    }
}
