package com.dlos.auth_service.repository;

import com.dlos.auth_service.model.RefreshToken;
import com.dlos.auth_service.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken,Long> {
    Optional<RefreshToken> findByTokenHash(String tokenHash);

    List<RefreshToken> findAllByUser(User user);

    void deleteByUser(User user);

    // optional cleanup helper
    List<RefreshToken> findAllByExpiresAtBefore(Instant time);
}
