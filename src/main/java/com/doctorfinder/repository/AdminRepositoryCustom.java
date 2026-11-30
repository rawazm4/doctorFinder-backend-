package com.doctorfinder.repository;

import com.doctorfinder.model.User;
import com.doctorfinder.responses.AdminDoctorResponse;

import java.util.List;

public interface AdminRepositoryCustom {
    User signupDoctor(User user, String specialization, Integer age, String practiceName, String practiceAddress, String city,
                            String clinicHours, Double latitude, Double longitude, String banner, String phoneNumber, Integer rating);

    AdminDoctorResponse updateDoctorProfile(User user, String specialization, Integer age, String practiceName, String practiceAddress, String city,
                            String clinicHours, Double latitude, Double longitude, String banner, String phoneNumber, Integer rating);

    List<AdminDoctorResponse> findAllDoctorsForAdmin();

    void deleteDoctorAccount(Long userId);

    void deletePatientAccount(Long userId);
}
