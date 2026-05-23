//package org.example.lcma.security;
//
//import org.example.lcma.model.Role;
//import org.example.lcma.model.User;
//import org.example.lcma.repository.UserRepository;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
//
//import java.util.HashSet;
//import java.util.Optional;
//import java.util.Set;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.when;
//
//@ExtendWith(MockitoExtension.class)
//class CustomUserDetailsServiceTest {
//
//    @Mock
//    private UserRepository userRepository;
//
//    @InjectMocks
//    private CustomUserDetailsService userDetailsService;
//
//    private User testUser;
//    private Role adminRole;
//    private Role userRole;
//
//    @BeforeEach
//    void setUp() {
//        adminRole = new Role("ADMIN", "Administrator role");
//        adminRole.setId(1L);
//        
//        userRole = new Role("USER", "User role");
//        userRole.setId(2L);
//
//        testUser = new User();
//        testUser.setId(1L);
//        testUser.setUsername("testuser");
//        testUser.setEmail("test@example.com");
//        testUser.setPassword("$2a$10$encodedPassword");
//        testUser.setEnabled(true);
//        testUser.setAccountNonLocked(true);
//        testUser.setAccountNonExpired(true);
//        testUser.setCredentialsNonExpired(true);
//
//        Set<Role> roles = new HashSet<>();
//        roles.add(adminRole);
//        roles.add(userRole);
//        testUser.setRoles(roles);
//    }
//
//    @Test
//    void testLoadUserByUsername_Success() {
//        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
//
//        UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");
//
//        assertNotNull(userDetails);
//        assertEquals("testuser", userDetails.getUsername());
//        assertEquals("$2a$10$encodedPassword", userDetails.getPassword());
//        assertTrue(userDetails.isEnabled());
//        assertTrue(userDetails.isAccountNonLocked());
//        assertTrue(userDetails.isAccountNonExpired());
//        assertTrue(userDetails.isCredentialsNonExpired());
//        
//        // Check authorities
//        Set<String> authorities = userDetails.getAuthorities().stream()
//                .map(GrantedAuthority::getAuthority)
//                .collect(java.util.stream.Collectors.toSet());
//        
//        assertTrue(authorities.contains("ROLE_ADMIN"));
//        assertTrue(authorities.contains("ROLE_USER"));
//    }
//
//    @Test
//    void testLoadUserByUsername_UserNotFound() {
//        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());
//
//        assertThrows(UsernameNotFoundException.class, () -> {
//            userDetailsService.loadUserByUsername("nonexistent");
//        });
//    }
//
//    @Test
//    void testLoadUserByUsername_DisabledUser() {
//        testUser.setEnabled(false);
//        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
//
//        UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");
//
//        assertFalse(userDetails.isEnabled());
//    }
//
//    @Test
//    void testLoadUserByUsername_LockedAccount() {
//        testUser.setAccountNonLocked(false);
//        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
//
//        UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");
//
//        assertFalse(userDetails.isAccountNonLocked());
//    }
//
//    @Test
//    void testLoadUserByUsername_ExpiredAccount() {
//        testUser.setAccountNonExpired(false);
//        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
//
//        UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");
//
//        assertFalse(userDetails.isAccountNonExpired());
//    }
//
//    @Test
//    void testLoadUserByUsername_ExpiredCredentials() {
//        testUser.setCredentialsNonExpired(false);
//        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
//
//        UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");
//
//        assertFalse(userDetails.isCredentialsNonExpired());
//    }
//
//    @Test
//    void testLoadUserByUsername_UserWithNoRoles() {
//        testUser.setRoles(new HashSet<>());
//        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
//
//        UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");
//
//        assertNotNull(userDetails);
//        assertTrue(userDetails.getAuthorities().isEmpty());
//    }
//}
//
