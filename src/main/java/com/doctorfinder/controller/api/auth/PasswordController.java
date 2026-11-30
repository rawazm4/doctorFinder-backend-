package com.doctorfinder.controller.api.auth;

import com.doctorfinder.request.ChangePasswordRequest;
import com.doctorfinder.request.PasswordResetRequest;
import com.doctorfinder.responses.ApiResponse;
import com.doctorfinder.security.AuthenticationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class PasswordController {
    private final AuthenticationService authenticationService;

    public PasswordController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse> changePassword(@RequestBody ChangePasswordRequest request) {

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        authenticationService.changePassword(
                email,
                request.getOldPassword(),
                request.getNewPassword(),
                request.getConfirmPassword());
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse("Password Changed Successfully", null));
    }

    @PostMapping("/request-password-reset")
    public ResponseEntity<ApiResponse> requestPasswordReset(@RequestParam String email) {
        authenticationService.requestPasswordReset(email);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse("Password Reset Requested Successfully", null));
    }

    @PostMapping("/password-reset")
    public ResponseEntity<ApiResponse> resetPassword(@RequestBody PasswordResetRequest request) {
        authenticationService.resetPassword(
                request.getEmail(),
                request.getPassword(),
                request.getConfirmPassword(),
                request.getToken());
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse("Password Reseted Successfully", null));
    }
}