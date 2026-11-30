package com.doctorfinder.service;

import com.doctorfinder.model.Doctor;
import com.doctorfinder.request.DoctorSearchRequest;
import com.doctorfinder.responses.DoctorResponse;

import java.util.List;

public interface DoctorService {
    List<DoctorResponse> searchDoctors(DoctorSearchRequest criteria);

    List<DoctorResponse> getAllDoctorsWithUserDetails();

//    List<DoctorResponse> getDoctorsBySpecialty(String specialty);
//    List<DoctorResponse> getDoctorsByPracticeName(String practiceName);

    Doctor findByUserId(Long userId);

    Doctor findById(Long id);

    Doctor save(Doctor doctor);

    Doctor update(Doctor doctor);

    void deleteById(Long id);

    boolean existsById(Long id);
}