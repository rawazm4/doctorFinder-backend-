package com.doctorfinder.controller.api;

import com.doctorfinder.model.User;
import com.doctorfinder.request.UpdatePatientProfileRequest;
import com.doctorfinder.responses.ApiResponse;
import com.doctorfinder.responses.PatientProfileResponse;
import com.doctorfinder.service.PatientService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RequestMapping("/patients")
@RestController
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @PreAuthorize("hasRole('PATIENT')")
    @PutMapping("/update-patient-profile")
    public ResponseEntity<ApiResponse> updatePatientProfile(@RequestBody UpdatePatientProfileRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();
        PatientProfileResponse result = patientService.updatePatientProfile(currentUser.getId(), request);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse("Successfully Updated Your Profile", Map.of("user", result)));
    }

    @PreAuthorize("hasRole('PATIENT')")
    @GetMapping("/patient-profile")
    public ResponseEntity<PatientProfileResponse> getPatientProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();
        Optional<PatientProfileResponse> result = patientService.getPatientProfile(currentUser.getId());
        return ResponseEntity.status(HttpStatus.OK)
                .body(result.orElse(null));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/get-all-patients")
    public ResponseEntity<?> getAllPatients() {
        return ResponseEntity.ok(patientService.getAllPatients());
    }
}
