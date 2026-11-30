package com.doctorfinder.repository;

import com.doctorfinder.responses.PatientProfileResponse;
import com.doctorfinder.responses.UserResponse;

import java.util.List;
import java.util.Optional;

public interface UserRepositoryCustom {
    List<UserResponse> findAllUsersWithDetails();
}