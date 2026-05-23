package org.example.lcma.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "captcha_tokens")
public class CaptchaToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String token;

    @Column(nullable = false, length = 10)
    private String answer;

    @Column(name = "expiry_date", nullable = false)
    private LocalDateTime expiryDate;

    public CaptchaToken() {
    }

    public CaptchaToken(String token, String answer, LocalDateTime expiryDate) {
        this.token = token;
        this.answer = answer;
        this.expiryDate = expiryDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public LocalDateTime getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDateTime expiryDate) { this.expiryDate = expiryDate; }
}
