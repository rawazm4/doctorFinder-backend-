package com.doctorfinder.service;

import com.doctorfinder.exception.PatientNotFoundException;
import com.doctorfinder.model.User;
import com.doctorfinder.repository.PatientRepository;
import com.doctorfinder.request.UpdatePatientProfileRequest;
import com.doctorfinder.responses.PatientProfileResponse;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PatientServiceImpl implements PatientService {
    private final PatientRepository patientRepository;

    public PatientServiceImpl(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public PatientProfileResponse updatePatientProfile(Long patientId, UpdatePatientProfileRequest request) {
        // Only plain patients: an admin or doctor account must not be changed through this
        User existing = patientRepository.findUserById(patientId)
                .orElseThrow(() -> new PatientNotFoundException(patientId));
        if (!existing.isOnlyPatient()) {
            throw new RuntimeException("Only patient accounts can be updated here");
        }

        // Perform update
        patientRepository.updatePatientProfile(
                patientId,
                request.getFirstName(),
                request.getLastName(),
                request.getEmail(),
                request.getPhoneNumber(),
                request.getProvince(),
                request.getAge(),
                request.getGender(),
                request.getProfilePicture()
        );

        // Read with a direct query: the entity loaded above still holds the old values
        return patientRepository.getPatientProfile(patientId)
                .orElseThrow(() -> new PatientNotFoundException(patientId));
    }

    @Override
    public java.util.Optional<PatientProfileResponse> getPatientProfile(Long patientId) {
        return Optional.ofNullable(patientRepository.getPatientProfile(patientId).orElseThrow(() -> new PatientNotFoundException("Profile does not found")));
    }

    @Override
    public List<PatientProfileResponse> getAllPatients() {
        return patientRepository.findAllPatients();
    }

    @Override
    public User findUserById(Long id) {
        return patientRepository.findUserById(id).orElse(null);
    }

    @Override
    public User findById(Long id) {
        Optional<User> user = patientRepository.findById(id);
        return user.orElse(null);
    }

    @Override
    public User save(User user) {
        return patientRepository.save(user);
    }

    @Override
    public User update(User user) {
        return patientRepository.save(user);
    }

    @Override
    public void deleteById(Long id) {
        patientRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return patientRepository.existsById(id);
    }
}
