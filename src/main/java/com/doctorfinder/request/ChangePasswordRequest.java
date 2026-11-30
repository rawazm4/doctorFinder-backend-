package com.doctorfinder.request;

import lombok.Getter;

@Getter
public class ChangePasswordRequest {
    private final String email;
    private final String oldPassword;
    private final String newPassword;
    private final String confirmPassword;

    public ChangePasswordRequest(String email, String oldPassword, String newPassword, String confirmPassword) {
        this.email = email;
        this.oldPassword = oldPassword;
        this.newPassword = newPassword;
        this.confirmPassword = confirmPassword;
    }
}
