// File: src/main/java/com/doctorfinder/security/RefreshTokenService.java
package com.doctorfinder.service;

import com.doctorfinder.model.RefreshToken;
import com.doctorfinder.model.User;
import com.doctorfinder.repository.RefreshTokenRepository;
import com.doctorfinder.security.JwtService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;

    public RefreshTokenServiceImpl(RefreshTokenRepository refreshTokenRepository, JwtService jwtService) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
    }

    @Transactional
    public RefreshToken createRefreshToken(User user, String token, long durationMinutes) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(token);
        refreshToken.setIssuedAt(LocalDateTime.now());
        refreshToken.setExpiresAt(LocalDateTime.now().plusMinutes(durationMinutes));
        return refreshTokenRepository.save(refreshToken);
    }

    @Transactional
    public RefreshToken rotateRefreshToken(String oldTokenHash, long durationMinutes) {
        RefreshToken oldToken = refreshTokenRepository.findByTokenHash(oldTokenHash)
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        if (oldToken.isRevoked() || oldToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Refresh token is no longer valid");
        }

        oldToken.setRevoked(true);
        refreshTokenRepository.save(oldToken);

        return createRefreshToken(oldToken.getUser(), jwtService.generateRefreshToken(oldToken.getUser()), durationMinutes);
    }

    @Override
    public void deleteRefreshToken(String tokenHash) {

    }

    @Override
    public boolean isTokenValid(String tokenHash) {
        return false;
    }

    @Override
    public boolean isTokenRevoked(String tokenHash) {
        return false;
    }

    @Override
    public void revokeToken(String tokenHash) {

    }

    @Override
    public String getUserIdFromToken(String tokenHash) {
        return "";
    }

    @Override
    public String getIssuedAtFromToken(String tokenHash) {
        return "";
    }

    @Override
    public String getExpiresAtFromToken(String tokenHash) {
        return "";
    }

    public boolean isRefreshTokenValid(RefreshToken token) {
        return !token.isRevoked() && token.getExpiresAt().isAfter(LocalDateTime.now());
    }
}