package com.doctorfinder.request;

import lombok.Getter;
@Getter
public class PasswordResetRequest {
    private final String email;
    private final String password;
    private final String confirmPassword;
    private final String token;

    public PasswordResetRequest(String email, String password, String confirmPassword, String token) {
        this.email = email;
        this.password = password;
        this.confirmPassword = confirmPassword;
        this.token = token;
    }
}