package com.doctorfinder.repository;

import com.doctorfinder.request.DoctorSearchRequest;
import com.doctorfinder.responses.DoctorResponse;

import java.util.List;

public interface DoctorRepositoryCustom {
    List<DoctorResponse> searchDoctors(DoctorSearchRequest criteria);

    List<DoctorResponse> findAllDoctorsWithUserDetails();
}