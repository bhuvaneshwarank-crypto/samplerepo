package org.example.lcma.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JwtTokenProviderTest {

    @InjectMocks
    private JwtTokenProvider jwtTokenProvider;

    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        // Set JWT configuration using reflection
        ReflectionTestUtils.setField(jwtTokenProvider, "secret",
                "test-secret-key-that-is-at-least-256-bits-long-for-hmac-sha-algorithm");
        ReflectionTestUtils.setField(jwtTokenProvider, "expiration", 86400000L); // 24 hours
        ReflectionTestUtils.setField(jwtTokenProvider, "refreshExpiration", 604800000L); // 7 days

        userDetails = User.builder()
                .username("testuser")
                .password("password")
                .authorities(new ArrayList<>())
                .build();
    }

    // ------------------ ACCESS TOKEN TESTS ------------------

    @Test
    void testGenerateAccessToken() {
        String token = jwtTokenProvider.generateAccessToken(userDetails);

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void testExtractUsernameFromAccessToken() {
        String token = jwtTokenProvider.generateAccessToken(userDetails);
        String username = jwtTokenProvider.extractUsername(token);

        assertEquals("testuser", username);
    }

    @Test
    void testExtractExpirationFromAccessToken() {
        String token = jwtTokenProvider.generateAccessToken(userDetails);
        Date expiration = jwtTokenProvider.extractExpiration(token);

        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }

    @Test
    void testValidateAccessToken_Valid() {
        String token = jwtTokenProvider.generateAccessToken(userDetails);
        assertTrue(jwtTokenProvider.validateToken(token, userDetails));
    }

    @Test
    void testValidateAccessToken_InvalidUsername() {
        String token = jwtTokenProvider.generateAccessToken(userDetails);

        UserDetails differentUser = User.builder()
                .username("differentuser")
                .password("password")
                .authorities(new ArrayList<>())
                .build();

        assertFalse(jwtTokenProvider.validateToken(token, differentUser));
    }

    @Test
    void testValidateAccessToken_ExpiredToken() throws InterruptedException {
        // Set very short expiration for testing
        ReflectionTestUtils.setField(jwtTokenProvider, "expiration", 1L);

        String token = jwtTokenProvider.generateAccessToken(userDetails);

        // Wait for token to expire
        Thread.sleep(10);

        assertFalse(jwtTokenProvider.validateToken(token, userDetails));
    }

    // ------------------ REFRESH TOKEN TESTS ------------------

    @Test
    void testGenerateRefreshToken() {
        String refreshToken = jwtTokenProvider.generateRefreshToken(userDetails);

        assertNotNull(refreshToken);
        assertFalse(refreshToken.isEmpty());
    }

    @Test
    void testValidateRefreshToken_Valid() {
        String refreshToken = jwtTokenProvider.generateRefreshToken(userDetails);

        assertTrue(jwtTokenProvider.validateToken(refreshToken, userDetails));
    }

    @Test
    void testValidateRefreshToken_Invalid() {
        String invalidToken = "invalid.token.here";
        assertFalse(jwtTokenProvider.validateToken(invalidToken));
    }

    // ------------------ CLAIMS TEST ------------------

    @Test
    void testExtractClaimFromAccessToken() {
        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("role", "ADMIN");

        // generateAccessToken does not currently support extra claims; if it did:
        String token = jwtTokenProvider.generateAccessToken(userDetails);
        String role = jwtTokenProvider.extractClaim(token, claims -> claims.get("role", String.class));

        // Since our current implementation doesn't set "role", this will be null
        assertNull(role);
    }

    // ------------------ VALIDATE TOKEN WITHOUT USER ------------------

    @Test
    void testValidateTokenWithoutUserDetails() {
        String token = jwtTokenProvider.generateAccessToken(userDetails);
        assertTrue(jwtTokenProvider.validateToken(token));
    }

    @Test
    void testValidateTokenInvalidTokenWithoutUser() {
        String invalidToken = "some.invalid.token";
        assertFalse(jwtTokenProvider.validateToken(invalidToken));
    }
}
