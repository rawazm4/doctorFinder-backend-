package com.doctorfinder.controller.api;

import com.doctorfinder.request.DoctorSearchRequest;
import com.doctorfinder.responses.DoctorResponse;
import com.doctorfinder.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/doctors")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;

    @PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
    @PostMapping("/search")
    public ResponseEntity<List<DoctorResponse>> search(@RequestBody DoctorSearchRequest req) {
        return ResponseEntity.ok(doctorService.searchDoctors(req));
    }

    @PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
    @GetMapping("get-doctors-patient")
    public ResponseEntity<List<DoctorResponse>> getAllDoctors() {
        List<DoctorResponse> doctors = doctorService.getAllDoctorsWithUserDetails();
        return ResponseEntity.ok(doctors);
    }

//    @PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
//    @GetMapping("get-doctors-specialty")
//    public ResponseEntity<List<DoctorResponse>> getDoctorsBySpecialty(String specialty) {
//        List<DoctorResponse> doctors = doctorService.getDoctorsBySpecialty(specialty);
//        return ResponseEntity.ok(doctors);
//    }
//
//    @PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
//    @GetMapping("get-doctors-practice-name")
//    public ResponseEntity<List<DoctorResponse>> getDoctorsByPracticeName(String practiceName) {
//        List<DoctorResponse> doctors = doctorService.getDoctorsByPracticeName(practiceName);
//        return ResponseEntity.ok(doctors);
//    }
}