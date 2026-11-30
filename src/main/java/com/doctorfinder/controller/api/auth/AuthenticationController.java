package com.doctorfinder.controller.api.auth;

import com.doctorfinder.request.LoginUserRequest;
import com.doctorfinder.request.RegisterUserRequest;
import com.doctorfinder.responses.ApiResponse;
import com.doctorfinder.responses.LoginResponse;
import com.doctorfinder.model.User;
import com.doctorfinder.security.AuthenticationService;
import com.doctorfinder.security.JwtService;
import com.doctorfinder.service.RefreshTokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {
    private final JwtService jwtService;
    private final AuthenticationService authenticationService;
    private final RefreshTokenService refreshTokenService;

    public AuthenticationController(JwtService jwtService, AuthenticationService authenticationService, RefreshTokenService refreshTokenService) {
        this.jwtService = jwtService;
        this.authenticationService = authenticationService;
        this.refreshTokenService = refreshTokenService;
    }

    @PostMapping("/signup")
    public ResponseEntity<User> register(@RequestBody RegisterUserRequest registerUserRequest) {
        User registeredUser = authenticationService.signup(registerUserRequest);
        return ResponseEntity.ok(registeredUser);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> authenticate(@RequestBody LoginUserRequest loginUserRequest) {
        User authenticatedUser = authenticationService.authenticate(loginUserRequest);
        String jwtAccessToken = jwtService.generateAccessToken(authenticatedUser);
        String jwtRefreshToken = jwtService.generateRefreshToken(authenticatedUser);
        refreshTokenService.createRefreshToken(authenticatedUser, jwtRefreshToken, jwtService.getRefreshTokenExpirationTime() / 60000);
        LoginResponse loginResponse = new LoginResponse(jwtAccessToken,jwtRefreshToken, jwtService.getAccessTokenExpirationTime(), jwtService.getRefreshTokenExpirationTime());
        return ResponseEntity.ok(loginResponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        String token = request.getHeader("Authorization").substring(7); // Remove "Bearer " prefix
        authenticationService.logout(token);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse("success.logout", null));
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<LoginResponse> authenticate(HttpServletRequest request, HttpServletResponse response) {
        return ResponseEntity.ok(authenticationService.refreshToken(request, response));
    }
}