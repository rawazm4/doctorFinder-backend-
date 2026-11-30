package com.doctorfinder.service;

import com.doctorfinder.model.User;
import com.doctorfinder.request.UpdatePatientProfileRequest;
import com.doctorfinder.responses.PatientProfileResponse;
import com.doctorfinder.responses.UserResponse;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public interface UserService {
    List<UserResponse> getAllUsersWithDetails();

    User findUserById(Long userId);

    User findById(Long id);

    User save(User user);

    User update(User user);

    void deleteById(Long id);

    boolean existsById(Long id);
}