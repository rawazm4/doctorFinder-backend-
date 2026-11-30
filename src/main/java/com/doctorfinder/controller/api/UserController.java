package com.doctorfinder.controller.api;

import com.doctorfinder.model.User;
import com.doctorfinder.request.UpdatePatientProfileRequest;
import com.doctorfinder.responses.ApiResponse;
import com.doctorfinder.responses.PatientProfileResponse;
import com.doctorfinder.responses.UserResponse;
import com.doctorfinder.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RequestMapping("/users")
@RestController
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all-users")
    public ResponseEntity<ApiResponse> getAllUsersWithDetails() {
        List<UserResponse> users = userService.getAllUsersWithDetails();
        Map<String, List<UserResponse>> result = Map.of("users", users);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse("success.allUsers", result));
    }
}