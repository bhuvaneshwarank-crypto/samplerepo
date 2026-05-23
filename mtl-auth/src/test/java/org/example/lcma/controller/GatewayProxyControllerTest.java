package org.example.lcma.controller;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.impl.DefaultClaims;
import io.jsonwebtoken.Jwts;
import org.example.lcma.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.*;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.RestOperations;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class GatewayProxyControllerTest {

    private MockMvc mockMvc;

    @Mock
    private RestOperations loadBalancedRestTemplate;

    @Mock
    private RestOperations localRestTemplate;

    private TestJwtTokenProvider tokenProvider;

    @InjectMocks
    private GatewayProxyController gatewayProxyController;

    @BeforeEach
    void setUp() {
        tokenProvider = new TestJwtTokenProvider();
        ReflectionTestUtils.setField(gatewayProxyController, "loadBalancedRestTemplate", loadBalancedRestTemplate);
        ReflectionTestUtils.setField(gatewayProxyController, "localRestTemplate", localRestTemplate);
        ReflectionTestUtils.setField(gatewayProxyController, "tokenProvider", tokenProvider);
        mockMvc = MockMvcBuilders.standaloneSetup(gatewayProxyController).build();
    }

    @Test
    void testProxyRequest_Success() throws Exception {
        String token = "valid.jwt.token";
        String bearerToken = "Bearer " + token;

        Claims claims = Jwts.claims()
                .subject("testuser")
                .add("type", "ACCESS")
                .add("email", "user@test.com")
                .add("roles", Arrays.asList("ROLE_USER"))
                .add("tenantId", 123L)
                .add("employerId", 456L)
                .build();

        tokenProvider.claimsToReturn = claims;

        ResponseEntity<byte[]> responseEntity = new ResponseEntity<>(
                "Success Response".getBytes(), 
                HttpStatus.OK
        );

        ArgumentCaptor<HttpEntity<byte[]>> entityCaptor = ArgumentCaptor.forClass(HttpEntity.class);

        when(loadBalancedRestTemplate.exchange(
                eq("http://MTL-ANNUITY-SERVICE/api/v1/annuity/orders"),
                eq(HttpMethod.GET),
                entityCaptor.capture(),
                eq(byte[].class)
        )).thenReturn(responseEntity);

        mockMvc.perform(get("/api/v1/annuity/orders")
                        .header("Authorization", bearerToken)
                        .header("X-Custom", "CustomValue"))
                .andExpect(status().isOk())
                .andExpect(result -> assertEquals("Success Response", new String(result.getResponse().getContentAsByteArray())));

        HttpEntity<byte[]> capturedEntity = entityCaptor.getValue();
        HttpHeaders capturedHeaders = capturedEntity.getHeaders();
        assertEquals("testuser", capturedHeaders.getFirst("X-User-Id"));
        assertEquals("user@test.com", capturedHeaders.getFirst("X-User-Email"));
        assertEquals("ROLE_USER", capturedHeaders.getFirst("X-Roles"));
        assertEquals("123", capturedHeaders.getFirst("X-Claim-tenantId"));
        assertEquals("456", capturedHeaders.getFirst("X-Claim-employerId"));
        assertEquals("CustomValue", capturedHeaders.getFirst("X-Custom"));
    }

    @Test
    void testProxyRequest_MissingAuthHeader() throws Exception {
        mockMvc.perform(get("/api/v1/annuity/orders"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Missing or invalid Authorization header"));

        verify(loadBalancedRestTemplate, never()).exchange(any(), any(), any(), eq(byte[].class));
    }

    @Test
    void testProxyRequest_InvalidToken() throws Exception {
        String token = "invalid.jwt.token";
        String bearerToken = "Bearer " + token;

        tokenProvider.exceptionToThrow = new RuntimeException("Token expired");

        mockMvc.perform(get("/api/v1/annuity/orders")
                        .header("Authorization", bearerToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("JWT validation failed: Token expired"));

        verify(loadBalancedRestTemplate, never()).exchange(any(), any(), any(), eq(byte[].class));
    }

    @Test
    void testProxyRequest_PublicPath_BypassAuth() throws Exception {
        ResponseEntity<byte[]> responseEntity = new ResponseEntity<>(
                "Public Swagger Response".getBytes(), 
                HttpStatus.OK
        );

        when(loadBalancedRestTemplate.exchange(
                eq("http://MTL-PORTAL-SERVICE/v3/api-docs"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(byte[].class)
        )).thenReturn(responseEntity);

        mockMvc.perform(get("/portal/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(result -> assertEquals("Public Swagger Response", new String(result.getResponse().getContentAsByteArray())));

        assertTrue(!tokenProvider.getClaimsCalled);
    }

    private static class TestJwtTokenProvider extends JwtTokenProvider {
        boolean getClaimsCalled = false;
        Claims claimsToReturn;
        RuntimeException exceptionToThrow;

        @Override
        public Claims getClaims(String token) {
            getClaimsCalled = true;
            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }
            return claimsToReturn;
        }
    }
}
