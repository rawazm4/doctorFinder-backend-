package com.doctorfinder.service;

import com.doctorfinder.model.User;
import com.doctorfinder.request.UpdatePatientProfileRequest;
import com.doctorfinder.responses.PatientProfileResponse;

import java.util.List;
import java.util.Optional;

public interface PatientService {
    PatientProfileResponse updatePatientProfile(Long patientId, UpdatePatientProfileRequest request);

    Optional<PatientProfileResponse> getPatientProfile(Long patientId);

    List<PatientProfileResponse> getAllPatients();

    User findUserById(Long userId);

    User findById(Long id);

    User save(User user);

    User update(User user);

    void deleteById(Long id);

    boolean existsById(Long id);

}
