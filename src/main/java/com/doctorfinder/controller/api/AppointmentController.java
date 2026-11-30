package com.doctorfinder.controller.api;

import com.doctorfinder.exception.SlotUnavailableException;
import com.doctorfinder.model.Doctor;
import com.doctorfinder.model.Role;
import com.doctorfinder.model.User;
import com.doctorfinder.repository.DoctorRepository;
import com.doctorfinder.request.AppointmentRequest;
import com.doctorfinder.request.ApproveAppointmentRequest;
import com.doctorfinder.request.UpdateAppointmentRequest;
import com.doctorfinder.responses.AppointmentResponse;
import com.doctorfinder.service.AppointmentService;
import com.doctorfinder.responses.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final DoctorRepository doctorRepository;

    @Autowired
    public AppointmentController(AppointmentService appointmentService, DoctorRepository doctorRepository) {
        this.appointmentService = appointmentService;
        this.doctorRepository = doctorRepository;
    }

    // For creating an appointment, we accept doctorId and (optionally) userId.
    // If the logged-in user is a patient, override the provided userId with current user’s ID.
    @PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
    @PostMapping("/create-appointment")
    public ResponseEntity<?> createAppointment(@RequestBody AppointmentRequest request) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = (User) authentication.getPrincipal();
            Long patientId = request.getUserId();
            // If current user is a patient they can't create appointments on behalf of others.
            if (currentUser.getRoles().stream().anyMatch(role -> role.getName().equals("PATIENT"))) {
                patientId = currentUser.getId();
            }
            AppointmentResponse response = appointmentService.createAppointment(
                    request.getDoctorId(),
                    patientId,
                    request.getDate(),
                    request.getTime(),
                    request.getDescription());
            return ResponseEntity.ok(response);
        } catch (SlotUnavailableException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating appointment: " + e.getMessage());
        }
    }

    @PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
    @PutMapping("/update-appointment")
    public ResponseEntity<?> updateAppointment(@RequestBody UpdateAppointmentRequest request) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = (User) authentication.getPrincipal();

            AppointmentResponse response = appointmentService.updateAppointment(
                    request.getAppointmentId(),
                    request.getDate(),
                    request.getTime(),
                    request.getDescription(),
                    currentUser.getId(),
                    currentUser.getRoles());

            return ResponseEntity.ok(response);
        } catch (SlotUnavailableException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating appointment: " + e.getMessage());
        }
    }


    @PreAuthorize("hasRole('PATIENT')")
    @PutMapping("/cancel-appointment/{appointmentId}")
    public ResponseEntity<?> cancelAppointment(@PathVariable Long appointmentId) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = (User) authentication.getPrincipal();
            return ResponseEntity.ok(appointmentService.cancelAppointment(appointmentId, currentUser.getId()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Update appointment status (for doctors and admins)
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    @PutMapping("/update-appointment-status")
    public ResponseEntity<?> updateAppointmentStatus(@RequestBody ApproveAppointmentRequest request) {
        try {
            Long doctorId = null;
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = (User) authentication.getPrincipal();

            if (currentUser.getRoles().stream().anyMatch(role -> role.getName().equals("DOCTOR"))) {
                Doctor doctor = doctorRepository.findByUserId(currentUser.getId())
                        .orElseThrow(() -> new RuntimeException("Doctor profile not found for user id " + currentUser.getId()));
                doctorId = doctor.getId();
            }

            AppointmentResponse response = appointmentService.updateAppointmentStatus(
                    request.getAppointmentId(),
                    doctorId,
                    request.getStatus(),
                    request.getRejectionReason(),
                    request.getNewDate(),
                    request.getNewTime(),
                    currentUser.getRoles());

            return ResponseEntity.ok(response);
        } catch (SlotUnavailableException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Appointment not found or failed to update: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating appointment status: " + e.getMessage());
        }
    }


    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    @PutMapping("/update-appointment-date-and-time")
    public ResponseEntity<?> updateDateAndTime(@RequestBody UpdateAppointmentRequest request) {
        try {
            Long doctorId = null;
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = (User) authentication.getPrincipal();

            if (currentUser.getRoles().stream().anyMatch(role -> role.getName().equals("DOCTOR"))) {
                Doctor doctor = doctorRepository.findByUserId(currentUser.getId())
                        .orElseThrow(() -> new RuntimeException("Doctor profile not found for user id " + currentUser.getId()));
                doctorId = doctor.getId();
            }

            AppointmentResponse response = appointmentService.updateAppointmentDateTime(
                    request.getAppointmentId(),
                    request.getDate(),
                    request.getTime(),
                    doctorId);
            return ResponseEntity.ok(response);
        } catch (SlotUnavailableException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating appointment date and time: " + e.getMessage());
        }
    }


    @PreAuthorize("hasRole('DOCTOR')")
    @GetMapping("/doctor/pending-appointments")
    public ResponseEntity<?> getPendingAppointmentsForDoctor() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User currentDoctor = (User) authentication.getPrincipal();

            Doctor doctor = doctorRepository.findByUserId(currentDoctor.getId())
                    .orElseThrow(() -> new RuntimeException("Doctor profile not found for user id " + currentDoctor.getId()));

            return ResponseEntity.ok(appointmentService.getPendingAppointmentsForDoctor(doctor.getId()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching pending appointments: " + e.getMessage());
        }
    }


    @PreAuthorize("hasRole('DOCTOR')")
    @GetMapping("/doctor/approved-appointments")
    public ResponseEntity<?> getApprovedAppointmentsForDoctor() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User currentDoctor = (User) authentication.getPrincipal();

            Doctor doctor = doctorRepository.findByUserId(currentDoctor.getId())
                    .orElseThrow(() -> new RuntimeException("Doctor profile not found for user id " + currentDoctor.getId()));

            return ResponseEntity.ok(appointmentService.getApprovedAppointmentsForDoctor(doctor.getId()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching approved appointments: " + e.getMessage());
        }
    }

    @PreAuthorize("hasRole('DOCTOR')")
    @GetMapping("/doctor/rejected-appointments")
    public ResponseEntity<?> getRejectedAppointmentsForDoctor() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User currentDoctor = (User) authentication.getPrincipal();

            Doctor doctor = doctorRepository.findByUserId(currentDoctor.getId())
                    .orElseThrow(() -> new RuntimeException("Doctor profile not found for user id " + currentDoctor.getId()));

            return ResponseEntity.ok(appointmentService.getRejectedAppointmentsForDoctor(doctor.getId()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching rejected appointments: " + e.getMessage());
        }
    }

    @PreAuthorize("hasRole('PATIENT')")
    @GetMapping("/patient/pending-appointments")
    public ResponseEntity<?> getPendingAppointmentsForPatient() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User currentPatient = (User) authentication.getPrincipal();
            return ResponseEntity.ok(appointmentService.getPendingAppointmentsForPatient(currentPatient.getId()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching pending appointments: " + e.getMessage());
        }
    }

    @PreAuthorize("hasRole('PATIENT')")
    @GetMapping("/patient/approved-appointments")
    public ResponseEntity<?> getApprovedAppointmentsForPatient() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User currentPatient = (User) authentication.getPrincipal();
            return ResponseEntity.ok(appointmentService.getApprovedAppointmentsForPatient(currentPatient.getId()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching approved appointments: " + e.getMessage());
        }
    }

    @PreAuthorize("hasRole('PATIENT')")
    @GetMapping("/patient/rejected-appointments")
    public ResponseEntity<?> getRejectedAppointmentsForPatient() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User currentPatient = (User) authentication.getPrincipal();
            return ResponseEntity.ok(appointmentService.getRejectedAppointmentsForPatient(currentPatient.getId()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching rejected appointments: " + e.getMessage());
        }
    }

    /** ============ ADMIN-SPECIFIC ENDPOINTS ============ **/

    // Delete appointment endpoint is for admins only.
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/admin/delete-appointment/{appointmentId}")
    public ResponseEntity<String> deleteAppointment(@PathVariable Long appointmentId) {
        try {
            appointmentService.deleteAppointment(appointmentId);
            return ResponseEntity.ok("Appointment deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting appointment: " + e.getMessage());
        }
    }

    // Admin endpoint to get all appointments
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/all-appointments")
    public ResponseEntity<?> getAllAppointments() {
        try {
            return ResponseEntity.ok(appointmentService.findAllAppointmentsForAdmin());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching all appointments: " + e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/doctor/{doctorId}/pending-appointments")
    public ResponseEntity<?> getPendingAppointmentsForAnyDoctor(@PathVariable Long doctorId) {
        try {
            return ResponseEntity.ok(appointmentService.getPendingAppointmentsForDoctor(doctorId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching pending appointments: " + e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/doctor/{doctorId}/approved-appointments")
    public ResponseEntity<?> getApprovedAppointmentsForAnyDoctor(@PathVariable Long doctorId) {
        try {
            return ResponseEntity.ok(appointmentService.getApprovedAppointmentsForDoctor(doctorId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching approved appointments: " + e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/doctor/{doctorId}/rejected-appointments")
    public ResponseEntity<?> getRejectedAppointmentsForAnyDoctor(@PathVariable Long doctorId) {
        try {
            return ResponseEntity.ok(appointmentService.getRejectedAppointmentsForDoctor(doctorId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching rejected appointments: " + e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/patient/{patientId}/pending-appointments")
    public ResponseEntity<?> getPendingAppointmentsForAnyPatient(@PathVariable Long patientId) {
        try {
            return ResponseEntity.ok(appointmentService.getPendingAppointmentsForPatient(patientId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching pending appointments: " + e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/patient/{patientId}/approved-appointments")
    public ResponseEntity<?> getApprovedAppointmentsForAnyPatient(@PathVariable Long patientId) {
        try {
            return ResponseEntity.ok(appointmentService.getApprovedAppointmentsForPatient(patientId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching approved appointments: " + e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/patient/{patientId}/rejected-appointments")
    public ResponseEntity<?> getRejectedAppointmentsForAnyPatient(@PathVariable Long patientId) {
        try {
            return ResponseEntity.ok(appointmentService.getRejectedAppointmentsForPatient(patientId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching rejected appointments: " + e.getMessage());
        }
    }

}











//// File: src/main/java/com/doctorfinder/controller/api/AppointmentController.java
//package com.doctorfinder.controller.api;
//
//import com.doctorfinder.request.AppointmentRequest;
//import com.doctorfinder.request.ApproveAppointmentRequest;
//import com.doctorfinder.request.UpdateAppointmentRequest;
//import com.doctorfinder.responses.AppointmentResponse;
//import com.doctorfinder.service.AppointmentService;
//import org.apache.coyote.Response;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/appointments")
//public class AppointmentController {
//
//    @Autowired
//    private final AppointmentService appointmentService;
//
//    public AppointmentController(AppointmentService appointmentService) {
//        this.appointmentService = appointmentService;
//    }
//
//    @PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
//    @PostMapping("/create-appointment")
//    public ResponseEntity<?> createAppointment(@RequestBody AppointmentRequest request) {
//        try {
//            AppointmentResponse response = appointmentService.createAppointment(
//                    request.getDoctorId(),
//                    request.getUserId(),
//                    request.getDate(),
//                    request.getTime(),
//                    request.getDescription());
//            return ResponseEntity.ok(response);
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body("Error creating appointment: " + e.getMessage());
//        }
//    }
//
//    @PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
//    @PutMapping("/update-appointment")
//    public ResponseEntity<?> updateAppointment(@RequestBody UpdateAppointmentRequest request) {
//        try {
//            AppointmentResponse response = appointmentService.updateAppointment(
//                    request.getAppointmentId(),
//                    request.getDate(),
//                    request.getTime(),
//                    request.getDescription());
//            return ResponseEntity.ok(response);
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body("Error updating appointment: " + e.getMessage());
//        }
//    }
//
//    @PreAuthorize("hasRole('ADMIN')")
//    @DeleteMapping("/delete-appointment/{appointmentId}")
//    public ResponseEntity<String> deleteAppointment(@PathVariable Long appointmentId) {
//        try {
//            appointmentService.deleteAppointment(appointmentId);
//            return ResponseEntity.ok("Appointment deleted successfully");
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body("Error deleting appointment: " + e.getMessage());
//        }
//    }
//
//    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
//    @PutMapping("/update-appointment-status")
//    public ResponseEntity<?> updateAppointmentStatus(@RequestBody ApproveAppointmentRequest request) {
//        try {
//            AppointmentResponse response = appointmentService.updateAppointmentStatus(
//                    request.getAppointmentId(),
//                    request.getDoctorId(),
//                    request.getStatus(),
//                    request.getRejectionReason(),
//                    request.getNewDate(),
//                    request.getNewTime());
//
//            return ResponseEntity.ok(response);
//        } catch (RuntimeException e) {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND)
//                    .body("Appointment not found or failed to approve: " + e.getMessage());
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body("Error approving appointment: " + e.getMessage());
//        }
//    }
//
//
//    @PutMapping("/update-appointment-date-and-time")
//    public ResponseEntity<?> updateDateAndTime(@RequestBody UpdateAppointmentRequest request) {
//        try {
//            AppointmentResponse response = appointmentService.updateAppointmentDateTime(
//                    request.getAppointmentId(),
//                    request.getDate(),
//                    request.getTime());
//            return ResponseEntity.ok(response);
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body("Error updating appointment date and time: " + e.getMessage());
//        }
//    }
//
//    @PreAuthorize("hasRole('ADMIN')")
//    @GetMapping("/all-appointments")
//    public ResponseEntity<?> getAllAppointments() {
//        try {
//            return ResponseEntity.ok(appointmentService.findAllAppointmentsForAdmin());
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body("Error fetching all appointments: " + e.getMessage());
//        }
//    }
//
//    // Doctor endpoints
//    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
//    @GetMapping("/doctor/{doctorId}/pending-appointments")
//    public ResponseEntity<?> getPendingAppointmentsForDoctor(@PathVariable Long doctorId) {
//        try {
//            return ResponseEntity.ok(appointmentService.getPendingAppointmentsForDoctor(doctorId));
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body("Error fetching pending appointments: " + e.getMessage());
//        }
//    }
//
//    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
//    @GetMapping("/doctor/{doctorId}/approved-appointments")
//    public ResponseEntity<?> getApprovedAppointmentsForDoctor(@PathVariable Long doctorId) {
//        try {
//            return ResponseEntity.ok(appointmentService.getApprovedAppointmentsForDoctor(doctorId));
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body("Error fetching approved appointments: " + e.getMessage());
//        }
//    }
//
//    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
//    @GetMapping("/doctor/{doctorId}/rejected-appointments")
//    public ResponseEntity<?> getRejectedAppointmentsForDoctor(@PathVariable Long doctorId) {
//        try {
//            return ResponseEntity.ok(appointmentService.getRejectedAppointmentsForDoctor(doctorId));
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body("Error fetching rejected appointments: " + e.getMessage());
//        }
//    }
//
//    // Patient endpoints
//    @PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
//    @GetMapping("/patient/{patientId}/pending-appointments")
//    public ResponseEntity<?> getPendingAppointmentsForPatient(@PathVariable Long patientId) {
//        try {
//            return ResponseEntity.ok(appointmentService.getPendingAppointmentsForPatient(patientId));
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body("Error fetching pending appointments: " + e.getMessage());
//        }
//    }
//
//    @PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
//    @GetMapping("/patient/{patientId}/approved-appointments")
//    public ResponseEntity<?> getApprovedAppointmentsForPatient(@PathVariable Long patientId) {
//        try {
//            return ResponseEntity.ok(appointmentService.getApprovedAppointmentsForPatient(patientId));
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body("Error fetching approved appointments: " + e.getMessage());
//        }
//    }
//
//    @PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
//    @GetMapping("/patient/{patientId}/rejected-appointments")
//    public ResponseEntity<?> getRejectedAppointmentsForPatient(@PathVariable Long patientId) {
//        try {
//            return ResponseEntity.ok(appointmentService.getRejectedAppointmentsForPatient(patientId));
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body("Error fetching rejected appointments: " + e.getMessage());
//        }
//    }
//}