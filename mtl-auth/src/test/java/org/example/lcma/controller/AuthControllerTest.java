//package org.example.lcma.controller;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.example.lcma.dto.LoginRequest;
//import org.example.lcma.dto.RefreshTokenRequest;
//import org.example.lcma.security.JwtTokenProvider;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.http.MediaType;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.userdetails.User;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.test.web.servlet.setup.MockMvcBuilders;
//import org.springframework.test.util.ReflectionTestUtils;
//
//import java.util.ArrayList;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.when;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@ExtendWith(MockitoExtension.class)
//class AuthControllerTest {
//
//    private MockMvc mockMvc;
//
//    @Mock
//    private AuthenticationManager authenticationManager;
//
//    @Mock
//    private JwtTokenProvider tokenProvider;
//
//    @Mock
//    private UserDetailsService userDetailsService;
//
//    private final ObjectMapper objectMapper = new ObjectMapper();
//
//    @InjectMocks
//    private AuthController authController;
//
//    private UserDetails userDetails;
//
//    @BeforeEach
//    void setUp() {
//        ReflectionTestUtils.setField(authController, "authenticationManager", authenticationManager);
//        ReflectionTestUtils.setField(authController, "tokenProvider", tokenProvider);
//        ReflectionTestUtils.setField(authController, "userDetailsService", userDetailsService);
//        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
//
//        userDetails = User.builder()
//                .username("testuser")
//                .password("password")
//                .authorities(new ArrayList<>())
//                .build();
//    }
//
//    @Test
//    void testLogin_Success() throws Exception {
//        LoginRequest loginRequest = new LoginRequest();
//        loginRequest.setUsername("testuser");
//        loginRequest.setPassword("password");
//
//        Authentication authentication = new UsernamePasswordAuthenticationToken(
//                userDetails, null, userDetails.getAuthorities());
//
//        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
//                .thenReturn(authentication);
//        when(tokenProvider.generateAccessToken(userDetails)).thenReturn("access.token");
//        when(tokenProvider.generateRefreshToken(userDetails)).thenReturn("refresh.token");
//
//        mockMvc.perform(post("/api/auth/login")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(loginRequest)))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.token").value("access.token"))
//                .andExpect(jsonPath("$.refreshToken").value("refresh.token"))
//                .andExpect(jsonPath("$.type").value("Bearer"));
//    }
//
//    @Test
//    void testLogin_InvalidCredentials() throws Exception {
//        LoginRequest loginRequest = new LoginRequest();
//        loginRequest.setUsername("testuser");
//        loginRequest.setPassword("wrongpassword");
//
//        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
//                .thenThrow(new org.springframework.security.authentication.BadCredentialsException("Invalid credentials"));
//
//        mockMvc.perform(post("/api/auth/login")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(loginRequest)))
//                .andExpect(status().isUnauthorized())
//                .andExpect(jsonPath("$.message").value("Invalid username or password"));
//    }
//
//    @Test
//    void testRefreshToken_Success() throws Exception {
//        RefreshTokenRequest refreshRequest = new RefreshTokenRequest();
//        refreshRequest.setRefreshToken("valid.refresh.token");
//
//        when(tokenProvider.validateToken("valid.refresh.token")).thenReturn(true);
//        when(tokenProvider.extractUsername("valid.refresh.token")).thenReturn("testuser");
//        when(userDetailsService.loadUserByUsername("testuser")).thenReturn(userDetails);
//        when(tokenProvider.generateAccessToken(userDetails)).thenReturn("access.token");
//
//        mockMvc.perform(post("/api/auth/refresh")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(refreshRequest)))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.token").value("new.access.token"))
//                .andExpect(jsonPath("$.type").value("Bearer"));
//    }
//
//    @Test
//    void testRefreshToken_InvalidToken() throws Exception {
//        RefreshTokenRequest refreshRequest = new RefreshTokenRequest();
//        refreshRequest.setRefreshToken("invalid.refresh.token");
//
//        when(tokenProvider.validateToken("invalid.refresh.token")).thenReturn(false);
//
//        mockMvc.perform(post("/api/auth/refresh")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(refreshRequest)))
//                .andExpect(status().isUnauthorized());
//    }
//
//    @Test
//    void testValidateToken_ValidToken() throws Exception {
//        String token = "valid.token";
//        String authHeader = "Bearer " + token;
//
//        when(tokenProvider.validateToken(token)).thenReturn(true);
//
//        mockMvc.perform(get("/api/auth/validate")
//                        .header("Authorization", authHeader))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.valid").value(true));
//    }
//
//    @Test
//    void testValidateToken_InvalidToken() throws Exception {
//        String token = "invalid.token";
//        String authHeader = "Bearer " + token;
//
//        when(tokenProvider.validateToken(token)).thenReturn(false);
//
//        mockMvc.perform(get("/api/auth/validate")
//                        .header("Authorization", authHeader))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.valid").value(false));
//    }
//
//    @Test
//    void testValidateToken_NoAuthorizationHeader() throws Exception {
//        mockMvc.perform(get("/api/auth/validate"))
//                .andExpect(status().isBadRequest())
//                .andExpect(jsonPath("$.message").exists());
//    }
//
//    @Test
//    void testValidateToken_InvalidHeaderFormat() throws Exception {
//        mockMvc.perform(get("/api/auth/validate")
//                        .header("Authorization", "InvalidFormat token"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.valid").value(false));
//    }
//}
//
