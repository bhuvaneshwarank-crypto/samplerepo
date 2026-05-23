package org.example.lcma.repository;

import org.example.lcma.model.CaptchaToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface CaptchaTokenRepository extends JpaRepository<CaptchaToken, Long> {
    Optional<CaptchaToken> findByToken(String token);
    void deleteByExpiryDateBefore(LocalDateTime date);
}
