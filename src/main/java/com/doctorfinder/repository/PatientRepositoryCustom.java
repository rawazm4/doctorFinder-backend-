package com.doctorfinder.repository;

import com.doctorfinder.responses.PatientProfileResponse;

import java.util.Optional;

public interface PatientRepositoryCustom {
    void updatePatientProfile(Long patientId, String firstName, String lastName,
                              String email, String phoneNumber, String province,
                              Integer age, String gender, String profilePicture);
    Optional<PatientProfileResponse> getPatientProfile(Long patientId);
}
