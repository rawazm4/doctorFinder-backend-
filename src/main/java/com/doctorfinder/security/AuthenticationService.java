// File: src/main/java/com/doctorfinder/security/AuthenticationService.java
package com.doctorfinder.security;

import com.doctorfinder.exception.InvalidPasswordException;
import com.doctorfinder.exception.UserNotFoundException;
import com.doctorfinder.model.Role;
import com.doctorfinder.repository.RoleRepository;
import com.doctorfinder.request.RegisterUserRequest;
import com.doctorfinder.repository.UserRepository;
import com.doctorfinder.request.LoginUserRequest;
import com.doctorfinder.request.VerifyUserRequest;
import com.doctorfinder.model.User;
import com.doctorfinder.responses.LoginResponse;
import com.doctorfinder.service.BlacklistedTokenService;
import com.doctorfinder.service.RefreshTokenService;
import com.doctorfinder.util.EmailValidator;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

@Service
public class AuthenticationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final AuthenticationManager authenticationManager;
    private final EmailService emailService;
    private final BlacklistedTokenService blacklistedTokenService;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;


    public AuthenticationService(
            UserRepository userRepository,
            AuthenticationManager authenticationManager,
            PasswordEncoder passwordEncoder,
            RoleRepository roleRepository,
            EmailService emailService, BlacklistedTokenService blacklistedTokenService, JwtService jwtService, RefreshTokenService refreshTokenService
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
        this.emailService = emailService;
        this.blacklistedTokenService = blacklistedTokenService;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    public User signup(RegisterUserRequest input) {
        if (!EmailValidator.isValid(input.getEmail())) {
            throw new RuntimeException("Invalid email address");
        }

        User user = new User(
                input.getFirstName(),
                input.getLastName(),
                input.getEmail(),
                input.getProvince(),
                input.getGender(),
                input.getAge(),
                input.getProfilePicture(), // Added profilePicture field
                passwordEncoder.encode(input.getPassword()),
                false, // locked
                input.getPhoneNumber(),
                generateVerificationCode(),
                LocalDateTime.now().plusMinutes(15)
        );

        // Fetch role directly
        Role patientRole = roleRepository.findByName("PATIENT");
        if (patientRole == null) {
            throw new RuntimeException("Role 'PATIENT' does not exist");
        }
        user.setRoles(Set.of(patientRole));

        user = userRepository.save(user);
        sendVerificationEmail(user);
        return user;
    }

    public User authenticate(LoginUserRequest input) {
        User user = userRepository.findByEmail(input.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.isEnabled()) {
//            user.setEnabled(true);
//            userRepository.save(user);
            throw new RuntimeException("Account not verified. Please verify your account.");
        }

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        input.getEmail(),
                        input.getPassword()
                )
        );

        return user;
    }
    
    public void logout(String token) {
        LocalDateTime expirationTime = jwtService.getExpirationFromToken(token).atStartOfDay();
        blacklistedTokenService.blacklistToken(token, expirationTime);
    }

    public LoginResponse refreshToken(HttpServletRequest request, HttpServletResponse response) {
        String refreshTokenHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (refreshTokenHeader == null || !refreshTokenHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Authorization header is missing or invalid");
        }
        String refreshToken = refreshTokenHeader.substring(7);
        if (blacklistedTokenService.isTokenBlacklisted(refreshToken)) {
            throw new RuntimeException("This refresh token is invalid. Please log in again.");
        }
        String userEmail = jwtService.extractUsername(refreshToken);
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (!jwtService.isRefreshTokenValid(refreshToken, user)) {
            throw new RuntimeException("Invalid refresh token");
        }
        long durationMinutes = jwtService.getRefreshTokenExpirationTime() / 60000;
        var newRefreshTokenEntity = refreshTokenService.rotateRefreshToken(refreshToken, durationMinutes);
        String newAccessToken = jwtService.generateAccessToken(user);
        return new LoginResponse(newAccessToken, newRefreshTokenEntity.getTokenHash(),
                jwtService.getAccessTokenExpirationTime(), jwtService.getRefreshTokenExpirationTime());
    }

    public void changePassword(String email, String oldPassword, String newPassword, String confirmPassword) {
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()) {
            throw new UserNotFoundException("User not found with email: " + email);
        }

        User user = optionalUser.get();

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new InvalidPasswordException("Old password is incorrect");
        }

        if (!newPassword.equals(confirmPassword)) {
            throw new InvalidPasswordException("Passwords do not match");
        }

        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new InvalidPasswordException("New password must be different from the old password");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }


    public void requestPasswordReset(String email) {
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            String resetPasswordToken = generateResetCode();
            user.setPasswordResetToken(resetPasswordToken);
            user.setPasswordResetExpiresAt(LocalDateTime.now().plusMinutes(30));
            sendPasswordResetEmail(user);
            userRepository.save(user);
        } else {
            throw new RuntimeException("User not found");
        }
    }

    public void resetPassword(String email, String newPassword, String confirmPassword, String token) {
        if (!newPassword.equals(confirmPassword)) {
            throw new RuntimeException("Passwords do not match");
        }
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            if (user.getPasswordResetToken().equals(token) &&
                    user.getPasswordResetExpiresAt().isAfter(LocalDateTime.now())) {
                user.setPassword(passwordEncoder.encode(newPassword));
                user.setPasswordResetToken(null);
                user.setPasswordResetExpiresAt(null);
                userRepository.save(user);
            } else {
                throw new RuntimeException("Invalid or expired token");
            }
        } else {
            throw new RuntimeException("User not found");
        }
    }

    public void verifyUser(VerifyUserRequest input) {
        Optional<User> optionalUser = userRepository.findByEmail(input.getEmail());
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            if (user.getVerificationCodeExpiresAt().isBefore(LocalDateTime.now())) {
                throw new RuntimeException("Verification code has expired");
            }
            if (user.getVerificationCode().equals(input.getVerificationCode())) {
                user.setEnabled(true);
                user.setVerificationCode(null);
                user.setVerificationCodeExpiresAt(null);
                userRepository.save(user);
            } else {
                throw new RuntimeException("Invalid verification code");
            }
        } else {
            throw new RuntimeException("User not found");
        }
    }

    public void resendVerificationCode(String email) {
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            if (user.isEnabled()) {
                throw new RuntimeException("Account is already verified");
            }
            user.setVerificationCode(generateVerificationCode());
            user.setVerificationCodeExpiresAt(LocalDateTime.now().plusHours(1));
            sendVerificationEmail(user);
            userRepository.save(user);
        } else {
            throw new RuntimeException("User not found");
        }
    }

    private void sendVerificationEmail(User user) {
        emailService.sendVerificationEmail(user.getEmail(), user.getVerificationCode());
    }

    private void sendPasswordResetEmail(User user) {
        emailService.sendPasswordResetEmail(user.getEmail(), user.getPasswordResetToken());
    }

    private String generateVerificationCode() {
        Random random = new Random();
        int code = random.nextInt(900000) + 100000;
        return String.valueOf(code);
    }

    private String generateResetCode() {
        SecureRandom random = new SecureRandom();
        return random.ints(48, 122)
                .filter(i -> Character.isLetterOrDigit(i))
                .limit(12)
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
                .toString();
    }
}