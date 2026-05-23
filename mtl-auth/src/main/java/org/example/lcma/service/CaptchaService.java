package org.example.lcma.service;

import org.example.lcma.model.CaptchaToken;
import org.example.lcma.repository.CaptchaTokenRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

@Service
public class CaptchaService {

    private static final Logger logger = LoggerFactory.getLogger(CaptchaService.class);
    private static final int EXPIRE_MINS = 2;
    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
    private static final int WIDTH = 160;
    private static final int HEIGHT = 50;

    @Autowired
    private CaptchaTokenRepository captchaTokenRepository;

    private final Random random = new Random();

    public CaptchaResponse generateCaptcha() {
        // 1. Generate random text
        String captchaText = generateRandomText(6);
        
        // 2. Generate Distorted Image
        String base64Image = generateCaptchaImage(captchaText);

        // 3. Save token to DB
        String token = UUID.randomUUID().toString();
        CaptchaToken captchaToken = new CaptchaToken(token, captchaText, LocalDateTime.now().plusMinutes(EXPIRE_MINS));
        captchaTokenRepository.save(captchaToken);

        return new CaptchaResponse(token, base64Image);
    }

    private String generateRandomText(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(CHARS.charAt(random.nextInt(CHARS.length())));
        }
        return sb.toString();
    }

    private String generateCaptchaImage(String text) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        // Background
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        // Add some noise (dots)
        g.setColor(Color.LIGHT_GRAY);
        for (int i = 0; i < 50; i++) {
            g.drawOval(random.nextInt(WIDTH), random.nextInt(HEIGHT), 2, 2);
        }

        // Add some noise (lines)
        for (int i = 0; i < 5; i++) {
            g.setColor(new Color(random.nextInt(255), random.nextInt(255), random.nextInt(255)));
            g.drawLine(random.nextInt(WIDTH), random.nextInt(HEIGHT), random.nextInt(WIDTH), random.nextInt(HEIGHT));
        }

        // Draw Text with slight distortion
        g.setFont(new Font("Arial", Font.BOLD, 28));
        for (int i = 0; i < text.length(); i++) {
            g.setColor(new Color(random.nextInt(150), random.nextInt(150), random.nextInt(150)));
            int x = 20 + (i * 22);
            int y = 35 + random.nextInt(10) - 5;
            g.drawString(String.valueOf(text.charAt(i)), x, y);
        }

        g.dispose();

        // Convert to Base64
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", baos);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (IOException e) {
            logger.error("Failed to generate CAPTCHA image", e);
            throw new RuntimeException("Failed to generate CAPTCHA image", e);
        }
    }

    public boolean validateCaptcha(String token, String answer) {
        if (token == null || token.trim().isEmpty() || answer == null || answer.trim().isEmpty()) {
            return false;
        }

        Optional<CaptchaToken> captchaOpt = captchaTokenRepository.findByToken(token);
        if (captchaOpt.isEmpty()) {
            logger.warn("Captcha validation failed: Token not found");
            return false;
        }

        CaptchaToken captchaToken = captchaOpt.get();

        // Check expiry FIRST, then delete (one-use enforcement)
        if (captchaToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            captchaTokenRepository.delete(captchaToken);
            logger.warn("Captcha validation failed: Token expired");
            return false;
        }

        // Delete token after use to prevent replay attacks
        captchaTokenRepository.delete(captchaToken);

        // Case-insensitive comparison for text-based captcha
        return captchaToken.getAnswer().equalsIgnoreCase(answer.trim());
    }

    public static class CaptchaResponse {
        private String token;
        private String image;

        public CaptchaResponse(String token, String image) {
            this.token = token;
            this.image = image;
        }

        public String getToken() { return token; }
        public String getImage() { return image; }
    }
}
