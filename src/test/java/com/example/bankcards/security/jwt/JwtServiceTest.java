package com.example.bankcards.security.jwt;

import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    @InjectMocks
    private JwtService jwtService;

    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        // Используем ReflectionTestUtils для установки приватных полей
        ReflectionTestUtils.setField(jwtService, "secret", "verySecretKeyThatIsLongEnoughForHS512Algorithm123");
        ReflectionTestUtils.setField(jwtService, "expiration", 3600000L); // 1 hour

        userDetails = User.builder()
                .username("test@example.com")
                .password("password")
                .authorities(Collections.emptyList())
                .build();
    }

    @Test
    void testGenerateToken() {
        String token = jwtService.generateToken(userDetails);

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void testExtractUsername() {
        String token = jwtService.generateToken(userDetails);
        String username = jwtService.extractUsername(token);

        assertEquals(userDetails.getUsername(), username);
    }

    @Test
    void testIsTokenValid() {
        String token = jwtService.generateToken(userDetails);
        boolean isValid = jwtService.isTokenValid(token, userDetails);

        assertTrue(isValid);
    }

    @Test
    void testIsTokenValid_WithExtraClaims() {
        Map<String, Object> extraClaims = Map.of("role", "ADMIN");
        String token = jwtService.generateToken(extraClaims, userDetails);
        boolean isValid = jwtService.isTokenValid(token, userDetails);

        assertTrue(isValid);
    }

    @Test
    void testIsTokenValid_InvalidToken() {
        // Создаем действительно невалидный токен (неправильная структура)
        String invalidToken = "invalid.token.format.without.proper.sections";
        boolean isValid = jwtService.isTokenValid(invalidToken, userDetails);

        assertFalse(isValid);
    }

    @Test
    void testIsTokenValid_ExpiredToken() {
        // Создаем отдельный сервис с очень коротким временем жизни токена
        JwtService shortExpirationService = new JwtService();
        ReflectionTestUtils.setField(shortExpirationService, "secret", "verySecretKeyThatIsLongEnoughForHS512Algorithm123");
        ReflectionTestUtils.setField(shortExpirationService, "expiration", 1L); // 1ms - почти мгновенное истечение

        String token = shortExpirationService.generateToken(userDetails);

        // Ждем, чтобы токен точно истек
        try {
            Thread.sleep(100); // 100ms должно быть достаточно
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Проверяем, что токен невалиден
        boolean isValid = jwtService.isTokenValid(token, userDetails);
        assertFalse(isValid);
    }

    @Test
    void testIsTokenValid_TamperedToken() {
        String validToken = jwtService.generateToken(userDetails);

        // Подделываем токен - меняем часть сигнатуры
        String[] parts = validToken.split("\\.");
        if (parts.length == 3) {
            String tamperedToken = parts[0] + "." + parts[1] + ".tamperedSignature";
            boolean isValid = jwtService.isTokenValid(tamperedToken, userDetails);
            assertFalse(isValid);
        }
    }

    @Test
    void testExtractClaim() {
        String token = jwtService.generateToken(userDetails);
        String subject = jwtService.extractClaim(token, claims -> claims.getSubject());

        assertEquals(userDetails.getUsername(), subject);
    }

    @Test
    void testExtractExpiration() {
        String token = jwtService.generateToken(userDetails);
        assertDoesNotThrow(() -> {
            // Используем публичный метод или тестируем через extractClaim
            jwtService.extractClaim(token, claims -> claims.getExpiration());
        });
    }

    @Test
    void testTokenWithDifferentUser() {
        String token = jwtService.generateToken(userDetails);

        UserDetails differentUser = User.builder()
                .username("different@example.com")
                .password("password")
                .authorities(Collections.emptyList())
                .build();

        boolean isValid = jwtService.isTokenValid(token, differentUser);
        assertFalse(isValid);
    }
}