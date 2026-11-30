package com.doctorfinder.service;

import com.doctorfinder.model.User;
import com.doctorfinder.repository.UserRepository;
import com.doctorfinder.request.UpdatePatientProfileRequest;
import com.doctorfinder.responses.PatientProfileResponse;
import com.doctorfinder.responses.UserResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public List<UserResponse> getAllUsersWithDetails() {
        return userRepository.findAllUsersWithDetails();
    }

    @Override
    public User findUserById(Long id) {
        return userRepository.findUserById(id).orElse(null);
    }

    @Override
    public User findById(Long id) {
        Optional<User> user = userRepository.findById(id);
        return user.orElse(null);
    }

    @Override
    public User save(User user) {
        return userRepository.save(user);
    }

    @Override
    public User update(User user) {
        return userRepository.save(user);
    }

    @Override
    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return userRepository.existsById(id);
    }
}