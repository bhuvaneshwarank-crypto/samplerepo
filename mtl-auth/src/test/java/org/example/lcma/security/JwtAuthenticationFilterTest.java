//package org.example.lcma.security;
//
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.core.userdetails.User;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.userdetails.UserDetailsService;
//
//import java.io.IOException;
//import java.util.ArrayList;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class JwtAuthenticationFilterTest {
//
//    @Mock
//    private JwtTokenProvider tokenProvider;
//
//    @Mock
//    private UserDetailsService userDetailsService;
//
//    @Mock
//    private HttpServletRequest request;
//
//    @Mock
//    private HttpServletResponse response;
//
//    @Mock
//    private FilterChain filterChain;
//
//    @InjectMocks
//    private JwtAuthenticationFilter jwtAuthenticationFilter;
//
//    private UserDetails userDetails;
//
//    @BeforeEach
//    void setUp() {
//        SecurityContextHolder.clearContext();
//        
//        userDetails = User.builder()
//                .username("testuser")
//                .password("password")
//                .authorities(new ArrayList<>())
//                .build();
//    }
//
//    @Test
//    void testDoFilterInternal_ValidToken() throws ServletException, IOException {
//        String token = "valid.jwt.token";
//        String bearerToken = "Bearer " + token;
//
//        when(request.getHeader("Authorization")).thenReturn(bearerToken);
//        when(tokenProvider.validateToken(token)).thenReturn(true);
//        when(tokenProvider.extractUsername(token)).thenReturn("testuser");
//        when(userDetailsService.loadUserByUsername("testuser")).thenReturn(userDetails);
//
//        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);
//
//        verify(tokenProvider).validateToken(token);
//        verify(tokenProvider).extractUsername(token);
//        verify(userDetailsService).loadUserByUsername("testuser");
//        verify(filterChain).doFilter(request, response);
//        
//        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
//    }
//
//    @Test
//    void testDoFilterInternal_NoAuthorizationHeader() throws ServletException, IOException {
//        when(request.getHeader("Authorization")).thenReturn(null);
//
//        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);
//
//        verify(tokenProvider, never()).validateToken(anyString());
//        verify(filterChain).doFilter(request, response);
//        
//        assertNull(SecurityContextHolder.getContext().getAuthentication());
//    }
//
//    @Test
//    void testDoFilterInternal_InvalidTokenFormat() throws ServletException, IOException {
//        when(request.getHeader("Authorization")).thenReturn("InvalidFormat token");
//
//        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);
//
//        verify(tokenProvider, never()).validateToken(anyString());
//        verify(filterChain).doFilter(request, response);
//    }
//
//    @Test
//    void testDoFilterInternal_InvalidToken() throws ServletException, IOException {
//        String token = "invalid.jwt.token";
//        String bearerToken = "Bearer " + token;
//
//        when(request.getHeader("Authorization")).thenReturn(bearerToken);
//        when(tokenProvider.validateToken(token)).thenReturn(false);
//
//        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);
//
//        verify(tokenProvider).validateToken(token);
//        verify(tokenProvider, never()).extractUsername(anyString());
//        verify(userDetailsService, never()).loadUserByUsername(anyString());
//        verify(filterChain).doFilter(request, response);
//    }
//
//    @Test
//    void testDoFilterInternal_ExceptionDuringProcessing() throws ServletException, IOException {
//        String token = "valid.jwt.token";
//        String bearerToken = "Bearer " + token;
//
//        when(request.getHeader("Authorization")).thenReturn(bearerToken);
//        when(tokenProvider.validateToken(token)).thenThrow(new RuntimeException("Token validation error"));
//
//        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);
//
//        verify(filterChain).doFilter(request, response);
//    }
//
//    @Test
//    void testDoFilterInternal_EmptyBearerToken() throws ServletException, IOException {
//        when(request.getHeader("Authorization")).thenReturn("Bearer ");
//
//        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);
//
//        verify(tokenProvider, never()).validateToken(anyString());
//        verify(filterChain).doFilter(request, response);
//    }
//}
//
