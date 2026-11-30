package com.doctorfinder.repository;

import com.doctorfinder.model.BlacklistedToken;
import org.springframework.data.repository.CrudRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface BlacklistedTokenRepository extends CrudRepository<BlacklistedToken, Long> {
    Optional<BlacklistedToken> findByToken(String token);
    void deleteByExpirationTimeBefore(LocalDateTime now);
}
