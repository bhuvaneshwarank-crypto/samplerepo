package org.example.lcma.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "rate_limits", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"identifier", "action_type"})
})
public class RateLimit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String identifier; // e.g., email or IP address

    @Column(name = "action_type", nullable = false, length = 50)
    private String actionType; // e.g., "OTP_REQUEST", "LOGIN_ATTEMPT"

    @Column(name = "request_count", nullable = false)
    private Integer requestCount = 0;

    @Column(name = "window_start", nullable = false)
    private LocalDateTime windowStart;

    public RateLimit() {
    }

    public RateLimit(String identifier, String actionType) {
        this.identifier = identifier;
        this.actionType = actionType;
        this.windowStart = LocalDateTime.now();
        this.requestCount = 0;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getIdentifier() { return identifier; }
    public void setIdentifier(String identifier) { this.identifier = identifier; }

    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }

    public Integer getRequestCount() { return requestCount; }
    public void setRequestCount(Integer requestCount) { this.requestCount = requestCount; }

    public LocalDateTime getWindowStart() { return windowStart; }
    public void setWindowStart(LocalDateTime windowStart) { this.windowStart = windowStart; }
}
