package com.doctorfinder.service;

import com.doctorfinder.exception.DoctorNotFoundException;
import com.doctorfinder.exception.PatientNotFoundException;
import com.doctorfinder.model.Doctor;
import com.doctorfinder.model.Role;
import com.doctorfinder.model.User;
import com.doctorfinder.repository.AdminRepository;
import com.doctorfinder.repository.DoctorRepository;
import com.doctorfinder.repository.RoleRepository;
import com.doctorfinder.repository.UserRepository;
import com.doctorfinder.request.RegisterDoctorRequest;
import com.doctorfinder.responses.AdminDoctorResponse;
import com.doctorfinder.responses.PatientProfileResponse;
import com.doctorfinder.util.EmailValidator;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

@Service
public class AdminServiceImpl implements AdminService {
    Logger logger = Logger.getLogger(AdminServiceImpl.class.getName());

    private final AdminRepository adminRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;


    public AdminServiceImpl(AdminRepository adminRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder, UserRepository userRepository, DoctorRepository doctorRepository) {
        this.adminRepository = adminRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
    }

    @Transactional
    @Override
    public User signupDoctor(RegisterDoctorRequest input) {
        User user = new User(
                input.getFirstName(),
                input.getLastName(),
                input.getEmail(),
                input.getProvince(),
                input.getGender(),
                input.getAge(),
                input.getProfilePicture(),
                passwordEncoder.encode(input.getPassword()),
                false,
                input.getPhoneNumber(),
                null,
                null
        );
        // Created by an admin, so no email verification is needed
        user.setEnabled(true);
        if (!EmailValidator.isValid(user.getEmail())) {
            throw new RuntimeException("Invalid email address");
        }
        return adminRepository.signupDoctor(
                user, input.getSpecialization(), input.getAge(), input.getPracticeName(), input.getPracticeAddress(),
                input.getCity(), input.getClinicHours(), input.getLatitude(), input.getLongitude(),
                input.getBanner(), input.getPhoneNumber(), input.getRating()
        );
    }

    @Transactional
    @Override
    public AdminDoctorResponse updateDoctorProfile(RegisterDoctorRequest input) {

        Doctor doctor = doctorRepository.findById(input.getId())
                .orElseThrow(() -> new RuntimeException("Doctor with id " + input.getId() + " not found"));

        User existingDoctor = doctor.getUser();
        existingDoctor.setFirstName(input.getFirstName());
        existingDoctor.setLastName(input.getLastName());
        existingDoctor.setEmail(input.getEmail());
        existingDoctor.setProvince(input.getProvince());
        existingDoctor.setGender(input.getGender());
        existingDoctor.setAge(input.getAge());
        existingDoctor.setPhoneNumber(input.getPhoneNumber());
        existingDoctor.setLocked(false);
        existingDoctor.setEnabled(true);
        existingDoctor.setProfilePicture(input.getProfilePicture());

        if (!EmailValidator.isValid(existingDoctor.getEmail())) {
            throw new RuntimeException("Invalid email address");
        }

        return adminRepository.updateDoctorProfile(
                existingDoctor, input.getSpecialization(), input.getAge(), input.getPracticeName(), input.getPracticeAddress(),
                input.getCity(), input.getClinicHours(), input.getLatitude(), input.getLongitude(),
                input.getBanner(), input.getPhoneNumber(), input.getRating()
        );
    }

    @Override
    public List<AdminDoctorResponse> getAllDoctorsForAdmin() {
        try {
            return adminRepository.findAllDoctorsForAdmin();
        } catch (Exception e) {
            logger.severe("Error during getAllDoctorsForAdmin: " + e.getMessage());
            throw e; // Re-throw the exception to propagate it
        }
    }

    @Override
    public Optional<AdminDoctorResponse> getDoctorById(Long id) {
        return Optional.ofNullable(adminRepository.findDoctorById(id)
                .orElseThrow(() -> new DoctorNotFoundException(id)));
    }

    @Override
    public Optional<PatientProfileResponse> getPatientProfileById(Long patientId) {
        return Optional.ofNullable(adminRepository.findPatientById(patientId)
                .orElseThrow(() -> new PatientNotFoundException(patientId)));
    }




    @Transactional
    @Override
    public void deleteDoctorAccount(Long userId) {
        adminRepository.deleteDoctorAccount(userId);
    }

    @Transactional
    @Override
    public void deletePatientAccount(Long userId) {
        // Check if the user has a doctor role
        Role doctorRole = roleRepository.findByName("DOCTOR");
        System.out.println("doctorRole: " + doctorRole);
        adminRepository.deletePatientAccount(userId);
    }
}
