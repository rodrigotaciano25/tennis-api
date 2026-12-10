package com.rodrigo.tennisapi.config;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    // Test-only key: 32 bytes, Base64-encoded, never used outside the tests.
    private static final String TEST_KEY = Base64.getEncoder()
            .encodeToString("0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8));

    private JwtService jwtService;
    private UserDetails user;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", TEST_KEY);
        ReflectionTestUtils.setField(jwtService, "expirationMs", 60_000L);
        user = org.springframework.security.core.userdetails.User
                .withUsername("player@example.com")
                .password("irrelevant")
                .authorities("USER")
                .build();
    }

    @Test
    void generatedToken_containsTheUsername() {
        String token = jwtService.generateToken(user);

        assertEquals("player@example.com", jwtService.extractUsername(token));
    }

    @Test
    void generatedToken_isValidForTheSameUser() {
        String token = jwtService.generateToken(user);

        assertTrue(jwtService.isTokenValid(token, user));
    }

    @Test
    void generatedToken_isNotValidForAnotherUser() {
        String token = jwtService.generateToken(user);
        UserDetails other = org.springframework.security.core.userdetails.User
                .withUsername("other@example.com")
                .password("irrelevant")
                .authorities("USER")
                .build();

        assertFalse(jwtService.isTokenValid(token, other));
    }

    @Test
    void expiredToken_isRejected() {
        ReflectionTestUtils.setField(jwtService, "expirationMs", -1_000L);
        String token = jwtService.generateToken(user);

        assertThrows(JwtException.class, () -> jwtService.isTokenValid(token, user));
    }

    @Test
    void tamperedToken_isRejected() {
        String token = jwtService.generateToken(user);

        assertThrows(JwtException.class, () -> jwtService.extractUsername(token + "x"));
    }
}
