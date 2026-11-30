package com.doctorfinder.service;

import com.doctorfinder.request.RegisterDoctorRequest;
import com.doctorfinder.responses.AdminDoctorResponse;
import com.doctorfinder.model.User;
import com.doctorfinder.responses.PatientProfileResponse;

import java.util.List;
import java.util.Optional;

public interface AdminService {
    User signupDoctor(RegisterDoctorRequest input);

    AdminDoctorResponse updateDoctorProfile(RegisterDoctorRequest input);

    List<AdminDoctorResponse> getAllDoctorsForAdmin();

    Optional<AdminDoctorResponse> getDoctorById(Long id);

    Optional<PatientProfileResponse> getPatientProfileById(Long patientId);

    void deleteDoctorAccount(Long userId);

    void deletePatientAccount(Long userId);

}