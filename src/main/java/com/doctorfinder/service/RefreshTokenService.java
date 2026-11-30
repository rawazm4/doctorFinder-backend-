package com.doctorfinder.service;

import com.doctorfinder.model.RefreshToken;
import com.doctorfinder.model.User;

public interface RefreshTokenService  {

    RefreshToken rotateRefreshToken(String oldTokenHash, long durationMinutes);

    RefreshToken createRefreshToken(User user, String token, long durationMinutes);

    void deleteRefreshToken(String tokenHash);

    boolean isTokenValid(String tokenHash);

    boolean isTokenRevoked(String tokenHash);

    void revokeToken(String tokenHash);

    String getUserIdFromToken(String tokenHash);

    String getIssuedAtFromToken(String tokenHash);

    String getExpiresAtFromToken(String tokenHash);
}
