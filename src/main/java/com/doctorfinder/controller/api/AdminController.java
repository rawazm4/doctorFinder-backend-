// AdminController.java
package com.doctorfinder.controller.api;

import com.doctorfinder.request.RegisterDoctorRequest;
import com.doctorfinder.request.UpdatePatientProfileRequest;
import com.doctorfinder.responses.AdminDoctorResponse;
import com.doctorfinder.responses.ApiResponse;
import com.doctorfinder.responses.FavoriteResponse;
import com.doctorfinder.responses.PatientProfileResponse;
import com.doctorfinder.service.AdminService;
import com.doctorfinder.model.User;
import com.doctorfinder.service.FavoriteService;
import com.doctorfinder.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private final AdminService adminService;
    private final PatientService patientService;
    private final FavoriteService favoriteService;

    public AdminController(AdminService adminService, PatientService patientService, FavoriteService favoriteService) {
        this.adminService = adminService;
        this.patientService = patientService;
        this.favoriteService = favoriteService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/signup-doctor")
    public ResponseEntity<User> signupDoctor(@RequestBody RegisterDoctorRequest request) {
        User user = adminService.signupDoctor(request);
        return ResponseEntity.ok(user);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/update-doctor-profile")
    public ResponseEntity<AdminDoctorResponse> updateDoctorProfile(@RequestBody RegisterDoctorRequest request) {
        AdminDoctorResponse response = adminService.updateDoctorProfile(request);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/update-patient-profile/{patientId}")
    public ResponseEntity<ApiResponse> updatePatientProfileForAdmin(@PathVariable Long patientId, @RequestBody UpdatePatientProfileRequest request) {
        PatientProfileResponse result = patientService.updatePatientProfile(patientId, request);
        return ResponseEntity.ok(new ApiResponse("Successfully Updated Patient Profile", Map.of("user", result)));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/get-doctors-admin")
    public ResponseEntity<?> getAllUsers() {
        try {
            List<AdminDoctorResponse> users = adminService.getAllDoctorsForAdmin();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e);
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/get-doctor-by-id/{id}")
    public ResponseEntity<?> getDoctorById(@PathVariable Long id) {
        try {
            Optional<AdminDoctorResponse> user = adminService.getDoctorById(id);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/get-patient-profile/{id}")
    public ResponseEntity<?> getPatientById(@PathVariable Long id) {
        try {
            Optional<PatientProfileResponse> patient = adminService.getPatientProfileById(id);
            return ResponseEntity.ok(patient);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete-doctor-account/{id}")
    public ResponseEntity<String> deleteDoctorAccount(@PathVariable Long id) {
        try {
            adminService.deleteDoctorAccount(id);
            return ResponseEntity.ok("Doctor account deleted successfully");
        }
        catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete-patient-account/{id}")
    public ResponseEntity<String> deletePatientAccount(@PathVariable Long id) {
        try {
            adminService.deletePatientAccount(id);
            return ResponseEntity.ok("Patient account deleted successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{userId}")
    public ResponseEntity<List<FavoriteResponse>> getFavorites(@PathVariable Long userId) {
        return ResponseEntity.ok(favoriteService.getFavoritesByUserId(userId));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{userId}/{doctorId}")
    public ResponseEntity<List<FavoriteResponse>> addFavorite(@PathVariable Long userId, @PathVariable Long doctorId) {
        favoriteService.addFavorite(userId, doctorId);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{userId}/{doctorId}")
    public ResponseEntity<List<FavoriteResponse>> removeFavorite(@PathVariable Long userId, @PathVariable Long doctorId) {
        favoriteService.removeFavorite(userId, doctorId);
        return ResponseEntity.ok().build();
    }
}