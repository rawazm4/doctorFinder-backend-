package com.doctorfinder.responses;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
public class LoginResponse {
    @JsonProperty("access-token")
    private final String accessToken;

    @JsonProperty("refresh-token")
    private final String refreshToken;

    @JsonProperty("access-token-expires-in")
    private final long accessTokenExpiresIn;

    @JsonProperty("refresh-token-expires-in")
    private final long refreshTokenExpiresIn;

    public LoginResponse(String accessToken, String refreshToken, long accessTokenExpiresIn, long refreshTokenExpiresIn) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.accessTokenExpiresIn = accessTokenExpiresIn;
        this.refreshTokenExpiresIn = refreshTokenExpiresIn;
    }
}
