package org.example.lcma.service;

import org.example.lcma.model.RateLimit;
import org.example.lcma.repository.RateLimitRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class RateLimitService {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitService.class);

    @Autowired
    private RateLimitRepository rateLimitRepository;

    // Constants for configuration
    private static final int MAX_REQUESTS = 3;
    private static final int TIME_WINDOW_MINUTES = 15;

    /**
     * Checks if the given identifier (e.g. email or IP) has exceeded the rate limit for an action.
     * If not exceeded, increments the count.
     *
     * @param identifier The user's email or IP address
     * @param actionType The action they are performing (e.g., "OTP_REQUEST")
     * @return true if allowed, false if rate limited
     */
    public boolean allowRequest(String identifier, String actionType) {
        Optional<RateLimit> limitOpt = rateLimitRepository.findByIdentifierAndActionType(identifier, actionType);

        if (limitOpt.isEmpty()) {
            // First time request
            RateLimit newLimit = new RateLimit(identifier, actionType);
            newLimit.setRequestCount(1);
            rateLimitRepository.save(newLimit);
            return true;
        }

        RateLimit limit = limitOpt.get();

        // Check if the time window has expired
        if (limit.getWindowStart().plusMinutes(TIME_WINDOW_MINUTES).isBefore(LocalDateTime.now())) {
            // Reset the window
            limit.setWindowStart(LocalDateTime.now());
            limit.setRequestCount(1);
            rateLimitRepository.save(limit);
            return true;
        }

        // Within the time window
        if (limit.getRequestCount() >= MAX_REQUESTS) {
            logger.warn("Rate limit exceeded for {} on action {}", identifier, actionType);
            return false;
        }

        limit.setRequestCount(limit.getRequestCount() + 1);
        rateLimitRepository.save(limit);
        return true;
    }

    /**
     * Resets the rate limit for a given identifier and action.
     */
    public void resetLimit(String identifier, String actionType) {
        Optional<RateLimit> limitOpt = rateLimitRepository.findByIdentifierAndActionType(identifier, actionType);
        limitOpt.ifPresent(limit -> {
            limit.setRequestCount(0);
            limit.setWindowStart(LocalDateTime.now().minusMinutes(TIME_WINDOW_MINUTES + 1)); // forcefully expire
            rateLimitRepository.save(limit);
        });
    }
}
