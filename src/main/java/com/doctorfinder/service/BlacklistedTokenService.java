package com.doctorfinder.service;

import java.time.LocalDateTime;

public interface BlacklistedTokenService {
    void blacklistToken(String token, LocalDateTime expirationTime);
    boolean isTokenBlacklisted(String token);
}
