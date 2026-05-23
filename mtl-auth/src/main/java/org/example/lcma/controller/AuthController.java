package org.example.lcma.controller;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.example.lcma.dto.ChangePasswordRequest;
import org.example.lcma.dto.ForgotPasswordRequest;
import org.example.lcma.dto.LoginRequest;
import org.example.lcma.dto.RefreshTokenRequest;
import org.example.lcma.dto.RegisterRequest;
import org.example.lcma.dto.ResendOtpRequest;
import org.example.lcma.dto.ResetPasswordRequest;
import org.example.lcma.dto.UserProfileResponse;
import org.example.lcma.dto.VerifyOtpRequest;
import org.example.lcma.model.RefreshToken;
import org.example.lcma.model.User;
import org.example.lcma.repository.RefreshTokenRepository;
import org.example.lcma.repository.RoleRepository;
import org.example.lcma.repository.UserRepository;
import org.example.lcma.security.JwtTokenProvider;
import org.example.lcma.service.CaptchaService;
import org.example.lcma.service.EmailService;
import org.example.lcma.service.RateLimitService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "JWT authentication controller")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    private static final String RESET_TOKEN_EXPIRY = "PT15M"; // 15 minutes
    // BUG-005: Use cryptographically secure random for OTP generation
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider jwtProvider;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    @Autowired
    private CaptchaService captchaService;

    @Autowired
    private RateLimitService rateLimitService;

//    @Autowired
//    private PendingUserRepository pendingUserRepository;

    // ============================================================
    // CAPTCHA — single endpoint: checks status + generates image only if needed
    // ============================================================
    @Operation(summary = "Check CAPTCHA requirement and get image if needed",
               description = "Pass ?email=xxx to get smart response. " +
                             "Returns captchaRequired=false if ≤3 failed attempts, " +
                             "or captchaRequired=true with token+image if >3 attempts.")
    @GetMapping("/captcha")
    public ResponseEntity<?> getCaptcha(@RequestParam(required = false) String email) {

        // If email is provided, check the failed attempt count first
        if (email != null && !email.isBlank()) {
            int failed = userRepository.findByContactEmail(email)
                    .map(u -> u.getFailedLoginAttempts() != null ? u.getFailedLoginAttempts() : 0)
                    .orElse(0);
            logger.debug("CAPTCHA check for {}: failedAttempts={}", email, failed);

            // Under threshold — no CAPTCHA needed, skip image generation entirely
            if (failed <= 3) {
                return ResponseEntity.ok(Map.of("captchaRequired", false, "failedAttempts", failed));
            }
        }

        // CAPTCHA is required — generate image + token and return together
        CaptchaService.CaptchaResponse captcha = captchaService.generateCaptcha();
        return ResponseEntity.ok(Map.of(
                "captchaRequired", true,
                "captchaToken", captcha.getToken(),
                "captchaImage", captcha.getImage()
        ));
    }

    // ============================================================
    // LOGIN -> ACCESS TOKEN + REFRESH TOKEN
    // ============================================================
    @Operation(summary = "Login Step 1: Verify Credentials")
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        logger.info("Login Step 1 attempt for email: {}", request.getEmail());

        // 1. Look up user first — needed to decide if CAPTCHA is required
        Optional<User> userOpt = userRepository.findByContactEmail(request.getEmail());
        int failedAttempts = userOpt
                .map(u -> u.getFailedLoginAttempts() != null ? u.getFailedLoginAttempts() : 0)
                .orElse(0);
        boolean captchaRequired = failedAttempts > 3;

        // 2. Validate CAPTCHA only when threshold exceeded (> 3 failed attempts)
        if (captchaRequired) {
            if (request.getCaptchaToken() == null || request.getCaptchaAnswer() == null ||
                !captchaService.validateCaptcha(request.getCaptchaToken(), request.getCaptchaAnswer())) {
                logger.warn("Login failed: Invalid CAPTCHA for {} (attempt #{})", request.getEmail(), failedAttempts);
                
                // Automatically generate captcha and return to frontend
                Map<String, Object> errResponse = new HashMap<>();
                errResponse.put("message", "Invalid or expired CAPTCHA");
                errResponse.put("captchaRequired", true);
                
                CaptchaService.CaptchaResponse captcha = captchaService.generateCaptcha();
                errResponse.put("captchaToken", captcha.getToken());
                errResponse.put("captchaImage", captcha.getImage());
                
                return ResponseEntity.status(400).body(errResponse);
            }
        }

        // 3. Check user exists
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("message", "email is not found"));
        }
        User user = userOpt.get();

        // 3. Check if account is locked
        if (!user.getAccountNonLocked()) {
            logger.warn("Login failed: Account locked for {}", request.getEmail());
            return ResponseEntity.status(403).body(Map.of("message", "Account is locked due to multiple failed login attempts. Please contact admin."));
        }

        try {
            // 4. Authenticate Password
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()));

            // 5. Successful authentication - Reset failed attempts and send OTP
            if (user.getFailedLoginAttempts() > 0) {
                user.setFailedLoginAttempts(0);
                userRepository.save(user);
            }

            // 6. Rate limit OTP requests
            if (!rateLimitService.allowRequest(request.getEmail(), "LOGIN_OTP")) {
                return ResponseEntity.status(429).body(Map.of("message", "Too many OTP requests. Please try again later."));
            }

            String otp = generateOtp();
            // BUG-002: Store hashed OTP — never store plain text
            user.setOtp(passwordEncoder.encode(otp));
            user.setOtpExpiry(LocalDateTime.now().plusMinutes(2));
            user.setOtpFailedAttempts(0);
            userRepository.save(user);

            emailService.sendOtpEmail(user.getContactEmail(), otp);

            logger.info("Login OTP sent to: {}", user.getContactEmail());
            return ResponseEntity.ok(Map.of(
                    "message", "Credentials verified. Please check your email for the OTP.",
                    "nextStep", "VERIFY_OTP"));

        } catch (BadCredentialsException e) {
            handleFailedLogin(user);
            
            // Check if failed attempts are now > 3 after this failure
            int newFailedAttempts = user.getFailedLoginAttempts() != null ? user.getFailedLoginAttempts() : 0;
            boolean nextAttemptRequiresCaptcha = newFailedAttempts > 3;

            Map<String, Object> errResponse = new HashMap<>();
            errResponse.put("message", "invalid password");
            errResponse.put("captchaRequired", nextAttemptRequiresCaptcha);

            if (nextAttemptRequiresCaptcha) {
                CaptchaService.CaptchaResponse captcha = captchaService.generateCaptcha();
                errResponse.put("captchaToken", captcha.getToken());
                errResponse.put("captchaImage", captcha.getImage());
            }

            return ResponseEntity.status(401).body(errResponse);
        } catch (Exception e) {
            logger.error("Error during login step 1 for {}: {}", request.getEmail(), e.getMessage(), e);
            return ResponseEntity.status(500).body(Map.of("error", "An error occurred during login"));
        }
    }

    @Operation(summary = "Login Step 1.5: Resend OTP")
    @PostMapping("/login/resend-otp")
    public ResponseEntity<?> resendLoginOtp(@Valid @RequestBody ResendOtpRequest request) {
        logger.info("Resend OTP request for email: {}", request.getEmail());

        Optional<User> userOpt = userRepository.findByContactEmail(request.getEmail());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "User not found"));
        }
        User user = userOpt.get();

        if (!user.getAccountNonLocked()) {
            logger.warn("Resend OTP failed: Account locked for {}", request.getEmail());
            return ResponseEntity.status(403).body(Map.of("message", "Account is locked. Please contact admin."));
        }

        try {
            if (!rateLimitService.allowRequest(request.getEmail(), "LOGIN_OTP")) {
                return ResponseEntity.status(429).body(Map.of("message", "Too many OTP requests. Please try again later."));
            }

            String otp = generateOtp();
            user.setOtp(passwordEncoder.encode(otp));
            user.setOtpExpiry(LocalDateTime.now().plusMinutes(2));
            user.setOtpFailedAttempts(0);
            userRepository.save(user);

            emailService.sendOtpEmail(user.getContactEmail(), otp);

            logger.info("Login OTP resent to: {}", user.getContactEmail());
            return ResponseEntity.ok(Map.of(
                    "message", "A new OTP has been sent. Please check your email.",
                    "nextStep", "VERIFY_OTP"));

        } catch (Exception e) {
            logger.error("Error during resend OTP for {}: {}", request.getEmail(), e.getMessage(), e);
            return ResponseEntity.status(500).body(Map.of("error", "An error occurred during OTP resend"));
        }
    }

    @Operation(summary = "Login Step 2: Verify OTP and Get Token")
    @PostMapping("/login/verify")
    public ResponseEntity<?> verifyLogin(@Valid @RequestBody VerifyOtpRequest request) {
        logger.info("Login Step 2 verification for: {}", request.getEmail());

        Optional<User> userOpt = userRepository.findByContactEmail(request.getEmail());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "User not found"));
        }
        User user = userOpt.get();

        // Check OTP expiry first
        if (user.getOtpExpiry() != null && user.getOtpExpiry().isBefore(LocalDateTime.now())) {
            user.setOtp(null);
            user.setOtpExpiry(null);
            user.setOtpFailedAttempts(0);
            userRepository.save(user);
            logger.warn("Expired OTP for user: {}", request.getEmail());
            return ResponseEntity.status(400).body(Map.of("message", "OTP has expired. Please request a new one."));
        }

        // BUG-002 + BUG-003: Use BCrypt matching + enforce attempt limit
        if (user.getOtp() == null || !passwordEncoder.matches(request.getOtp(), user.getOtp())) {
            int attempts = (user.getOtpFailedAttempts() == null ? 0 : user.getOtpFailedAttempts()) + 1;
            user.setOtpFailedAttempts(attempts);
            if (attempts >= 5) {
                // Invalidate OTP after 5 wrong attempts
                user.setOtp(null);
                user.setOtpExpiry(null);
                user.setOtpFailedAttempts(0);
                userRepository.save(user);
                logger.warn("OTP invalidated after 5 failed attempts for: {}", request.getEmail());
                return ResponseEntity.status(400).body(Map.of("message", "Too many invalid OTP attempts. Please request a new OTP."));
            }
            userRepository.save(user);
            logger.warn("Invalid OTP for user: {} ({} attempts)", request.getEmail(), attempts);
            return ResponseEntity.status(400).body(Map.of(
                "message", "Invalid OTP. " + (5 - attempts) + " attempt(s) remaining."
            ));
        }

        try {
            // 2. Clear OTP, reset counters, generate tokens
            user.setOtp(null);
            user.setOtpExpiry(null);
            user.setOtpFailedAttempts(0);
            user.setLastLoginDate(LocalDateTime.now());
            userRepository.save(user);

            rateLimitService.resetLimit(request.getEmail(), "LOGIN_OTP");

            UserDetails userDetails = userDetailsService.loadUserByUsername(user.getContactEmail());
            String accessToken = jwtProvider.generateAccessToken(userDetails);
            String refreshToken = jwtProvider.generateRefreshToken(userDetails);

            RefreshToken rt = refreshTokenRepository.findByUser(user).orElse(new RefreshToken());
            rt.setUser(user);
            rt.setToken(refreshToken);
            rt.setExpiryDate(Instant.now().plusSeconds(60 * 60 * 24 * 30)); 
            refreshTokenRepository.save(rt);

            Map<String, Object> response = new HashMap<>();
            response.put("accessToken", accessToken);
            response.put("refreshToken", refreshToken);
            response.put("tokenType", "Bearer");
            response.put("username", user.getUsername());
            response.put("email", user.getContactEmail());

            logger.info("User logged in successfully after OTP: {}", user.getContactEmail());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error during login verification for {}: {}", request.getEmail(), e.getMessage(), e);
            return ResponseEntity.status(500).body(Map.of("error", "An error occurred during verification"));
        }
    }

    // ============================================================
    // REFRESH ACCESS TOKEN USING REFRESH TOKEN
    // ============================================================
    @Operation(summary = "Refresh access token")
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody RefreshTokenRequest request) {
        logger.debug("Refresh token request received");
        String refreshToken = request.getRefreshToken();

        // BUG-013: validate expiry AND ensure it is actually a REFRESH token (not ACCESS)
        if (!jwtProvider.validateToken(refreshToken) || !jwtProvider.isRefreshToken(refreshToken)) {
            logger.warn("Invalid or wrong-type refresh token provided");
            return ResponseEntity.status(401).body(Map.of("message", "Invalid refresh token"));
        }

        // verify it is stored in DB
        Optional<RefreshToken> stored = refreshTokenRepository.findByToken(refreshToken);

        if (stored.isEmpty()) {
            logger.warn("Refresh token not found in database, possible revocation");
            return ResponseEntity.status(401).body(Map.of("message", "Refresh token revoked"));
        }

        String username = jwtProvider.extractUsername(refreshToken);
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

        // create new access token
        String newAccessToken = jwtProvider.generateAccessToken(userDetails);

        Map<String, Object> response = new HashMap<>();
        response.put("accessToken", newAccessToken);
        response.put("tokenType", "Bearer");

        return ResponseEntity.ok(response);
    }

    // ============================================================
    // LOGOUT -> DELETE REFRESH TOKEN
    // ============================================================
    @Operation(summary = "Logout")
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody RefreshTokenRequest request) {
        String token = request.getRefreshToken();
        logger.debug("Logout request received, revoking refresh token");

        Optional<RefreshToken> rtOpt = refreshTokenRepository.findByToken(token);
        if (rtOpt.isPresent()) {
            User user = rtOpt.get().getUser();
            user.setLastLogoutAt(LocalDateTime.now());
            userRepository.save(user);
        }

        refreshTokenRepository.deleteByToken(token);
        logger.info("User logged out successfully");

        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    @Operation(summary = "Get current user profile")
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            return ResponseEntity.status(401).body(Map.of("message", "User not authenticated"));
        }

        String email = authentication.getName();
        logger.debug("Fetching profile for user: {}", email);

        Optional<User> userOpt = userRepository.findByContactEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "User not found"));
        }

        User user = userOpt.get();
        UserProfileResponse response = new UserProfileResponse();
        response.setUserId(user.getUserId());
        response.setTenantId(user.getTenantId());
        response.setUsername(user.getUsername());
        response.setContactEmail(user.getContactEmail());
        response.setFirstName(user.getFirstName());
        response.setMiddleName(user.getMiddleName());
        response.setLastName(user.getLastName());
        response.setContactNumber(user.getContactNumber());
        response.setCreatedDate(user.getCreatedDate());
        response.setIsActive(user.getIsActive());
        
        Set<String> roles = new HashSet<>();
        user.getRoles().forEach(role -> roles.add(role.getName()));
        response.setRoles(roles);

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "User registration")
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody RegisterRequest request) {
        logger.info("Registration attempt for email: {}", request.getContactEmail());

        if (userRepository.existsByUsername(request.getUsername())) {
            logger.warn("Registration failed: Username {} is already taken", request.getUsername());
            return ResponseEntity.badRequest().body(Map.of("message", "Username is already taken"));
        }

        if (userRepository.existsByContactEmail(request.getContactEmail())) {
            logger.warn("Registration failed: Email {} is already in use", request.getContactEmail());
            return ResponseEntity.badRequest().body(Map.of("message", "Email is already in use"));
        }

        try {
            User user = new User();
            user.setUsername(request.getUsername());
            user.setContactEmail(request.getContactEmail());
            user.setFirstName(request.getFirstName());
            user.setMiddleName(request.getMiddleName());
            user.setLastName(request.getLastName());
            user.setContactNumber(request.getContactNumber());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            
            // Set Tenant
            user.setTenantId(request.getTenantId() != null ? request.getTenantId() : 1L);
            
            // Assign roles
            if (request.getRoles() != null && !request.getRoles().isEmpty()) {
                for (String roleName : request.getRoles()) {
                    roleRepository.findByName(roleName).ifPresent(user::addRole);
                }
            } else {
                roleRepository.findByName("ROLE_USER").ifPresent(user::addRole);
            }

            userRepository.save(user);
            logger.info("User registered successfully: {}", user.getUsername());

            try {
                emailService.sendWelcomeEmail(user.getContactEmail());
            } catch (Exception e) {
                logger.error("Failed to send welcome email to: {}", user.getContactEmail(), e);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("message", "User registered successfully");
            response.put("username", user.getUsername());
            response.put("email", user.getContactEmail());

            return ResponseEntity.status(201).body(response);
        } catch (Exception e) {
            logger.error("Error during user registration: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(Map.of("error", "An error occurred during registration"));
        }
    }

    // ============================================================
    // FORGOT PASSWORD
    // ============================================================
    @Operation(summary = "Forgot password")
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        logger.info("Forgot password request for email: {}", request.getEmail());

        // 1. Validate Rate Limit
        if (!rateLimitService.allowRequest(request.getEmail(), "FORGOT_PASSWORD_OTP")) {
            return ResponseEntity.status(429).body(Map.of("message", "Too many reset attempts. Please try again later."));
        }

        Optional<User> userOpt = userRepository.findByContactEmail(request.getEmail());
        if (userOpt.isEmpty()) {
            logger.info("Forgot password: email not found: {}", request.getEmail());
            return ResponseEntity.status(400).body(Map.of(
                    "message", "no email found with this email"
            ));
        }

        try {
            User user = userOpt.get();

            // Generate reset token valid for 5 minutes
            String resetToken = UUID.randomUUID().toString();
            user.setResetToken(resetToken);
            user.setResetTokenExpiry(new Date(System.currentTimeMillis() + 5 * 60 * 1000));

            userRepository.save(user);

            logger.info("Password reset token generated for user: {}", user.getContactEmail());

            emailService.sendPasswordResetEmail(user.getContactEmail(), resetToken);
            return ResponseEntity.ok(Map.of(
                    "message", "If that email is registered, an token will be sent to email."
            ));
        } catch (Exception e) {
            logger.error("Error processing forgot password request: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(Map.of("error", "An error occurred while processing your request"));
        }
    }

    // ============================================================
    // RESET PASSWORD
    // ============================================================
    @Operation(summary = "Reset password")
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        logger.info("Password reset request for user email: {}", request.getEmail());

        if (request.getToken() == null || request.getToken().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Reset token is required"));
        }

        Optional<User> userOpt = userRepository.findByContactEmail(request.getEmail());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "User not found"));
        }

        User user = userOpt.get();

        // Verify Reset Token
        if (user.getResetToken() == null || !user.getResetToken().equals(request.getToken())) {
            logger.warn("Reset password failed: Invalid reset token for user {}", request.getEmail());
            return ResponseEntity.status(400).body(Map.of("message", "Invalid reset token"));
        }

        // Verify Reset Token Expiry
        if (user.getResetTokenExpiry() != null && user.getResetTokenExpiry().before(new Date())) {
            logger.warn("Reset password failed: Reset token expired for user {}", request.getEmail());
            return ResponseEntity.status(400).body(Map.of("message", "Reset token has expired"));
        }

        try {
            // Update password and clear Reset Token
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
            user.setResetToken(null);
            user.setResetTokenExpiry(null);
            
            // Also unlock the account if it was locked due to failed logins
            user.setFailedLoginAttempts(0);
            user.setAccountNonLocked(true);
            
            userRepository.save(user);

            rateLimitService.resetLimit(request.getEmail(), "FORGOT_PASSWORD_OTP");

            logger.info("Password successfully reset for user: {}", user.getContactEmail());

            return ResponseEntity.ok(Map.of("message", "Password reset successful. You can now log in."));
        } catch (Exception e) {
            logger.error("Error resetting password for user {}: {}", request.getEmail(), e.getMessage(), e);
            return ResponseEntity.status(500).body(Map.of("error", "An error occurred while resetting your password"));
        }
    }
    @Operation(summary = "change password")
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        logger.info("Change password request for user: {}", request.getEmail());

        // BUG-004: Verify that the authenticated user can only change their OWN password
        Authentication authCtx = SecurityContextHolder.getContext().getAuthentication();
        if (authCtx == null || !authCtx.isAuthenticated() || "anonymousUser".equals(authCtx.getPrincipal())) {
            return ResponseEntity.status(401).body(Map.of("message", "Authentication required"));
        }
        if (!authCtx.getName().equals(request.getEmail())) {
            logger.warn("Change password denied: {} tried to change password for {}", authCtx.getName(), request.getEmail());
            return ResponseEntity.status(403).body(Map.of("message", "You can only change your own password"));
        }

        // 1. Find user by email
        Optional<User> userOpt = userRepository.findByContactEmail(request.getEmail());
        if (userOpt.isEmpty()) {
            logger.warn("Change password failed: User not found - {}", request.getEmail());
            return ResponseEntity.status(404).body(Map.of("message", "User not found"));
        }

        User user = userOpt.get();

        // 2. Verify old password
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            logger.warn("Change password failed: Incorrect old password for user {}", request.getEmail());
            return ResponseEntity.status(400).body(Map.of("message", "Incorrect old password"));
        }

        // 3. Verify new password and confirm password match
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            logger.warn("Change password failed: New passwords do not match for user {}", request.getEmail());
            return ResponseEntity.status(400).body(Map.of("message", "New passwords do not match"));
        }

        // 4. Check if new password is the same as old password
        if (request.getOldPassword().equals(request.getNewPassword())) {
            logger.warn("Change password failed: New password is the same as the old password for user {}", request.getEmail());
            return ResponseEntity.status(400).body(Map.of("message", "New password cannot be the same as the old password"));
        }

        try {
            // 4. Update password
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
            userRepository.save(user);

            logger.info("Password successfully changed for user: {}", user.getContactEmail());
            return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
        } catch (Exception e) {
            logger.error("Error changing password for user {}: {}", request.getEmail(), e.getMessage(), e);
            return ResponseEntity.status(500).body(Map.of("error", "An error occurred while changing your password"));
        }
    }

    private String generateOtp() {
        // BUG-005: Use cryptographically secure random
        return String.format("%06d", SECURE_RANDOM.nextInt(1000000));
    }

    private void handleFailedLogin(User user) {
        int failedAttempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(failedAttempts);

        if (failedAttempts >= 5) {
            user.setAccountNonLocked(false);
            logger.warn("Account locked for {} after 5 failed attempts", user.getContactEmail());
        } else {
            logger.warn("Failed login attempt {} for email: {}", failedAttempts, user.getContactEmail());
        }
        userRepository.save(user);
    }
}
