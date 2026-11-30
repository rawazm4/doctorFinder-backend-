package com.doctorfinder.service;

import com.doctorfinder.model.Doctor;
import com.doctorfinder.repository.DoctorRepository;
import com.doctorfinder.request.DoctorSearchRequest;
import com.doctorfinder.responses.DoctorResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;

    @Autowired
    public DoctorServiceImpl(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    @Override
    public List<DoctorResponse> searchDoctors(DoctorSearchRequest criteria) {
        return doctorRepository.searchDoctors(criteria);
    }

    @Override
    public List<DoctorResponse> getAllDoctorsWithUserDetails() {
        return doctorRepository.findAllDoctorsWithUserDetails();
    }

//    @Override
//    public List<DoctorResponse> getDoctorsBySpecialty(String specialty) {
//        return doctorRepository.findDoctorsBySpecialty(specialty);
//    }
//    @Override
//    public List<DoctorResponse> getDoctorsByPracticeName(String practiceName) {
//        return doctorRepository.findDoctorsByPracticeName(practiceName);
//    }

    @Override
    public Doctor findByUserId(Long userId) {
        return doctorRepository.findByUserId(userId).orElse(null);
    }

    @Override
    public Doctor findById(Long id) {
        Optional<Doctor> doctor = doctorRepository.findById(id);
        return doctor.orElse(null);
    }

    @Override
    public Doctor save(Doctor doctor) {
        return doctorRepository.save(doctor);
    }

    @Override
    public Doctor update(Doctor doctor) {
        return doctorRepository.save(doctor);
    }

    @Override
    public void deleteById(Long id) {
        doctorRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return doctorRepository.existsById(id);
    }
}