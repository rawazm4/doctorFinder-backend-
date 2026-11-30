package com.doctorfinder.repository;

import com.doctorfinder.model.Doctor;
import com.doctorfinder.responses.DoctorResponse;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface DoctorRepository extends CrudRepository<Doctor, Long>, DoctorRepositoryCustom {
    Optional<Doctor> findByUserId(Long doctorId);
    Optional<Doctor> findById(Long id);

//    @Query("SELECT new com.doctorfinder.responses.DoctorResponse(" +
//            "d.id, d.specialization, d.practiceName, d.practiceAddress, d.city, " +
//            "d.rating, d.clinicHours, d.phoneNumber, d.latitude, d.longitude, d.banner, d.age, d.user.gender," +
//            "d.user.id, d.user.email, d.user.firstName, d.user.lastName, d.user.profilePicture) " +
//            "FROM Doctor d WHERE d.practiceName = :practiceName")
//    List<DoctorResponse> findDoctorsByPracticeName(@Param("practiceName") String practiceName);
//
//    @Query("SELECT new com.doctorfinder.responses.DoctorResponse(" +
//            "d.id, d.specialization, d.practiceName, d.practiceAddress, d.city, " +
//            "d.rating, d.clinicHours, d.phoneNumber, d.latitude, d.longitude, d.banner, d.age, d.user.gender," +
//            "d.user.id, d.user.email, d.user.firstName, d.user.lastName, d.user.profilePicture) " +
//            "FROM Doctor d WHERE d.specialization = :specialty")
//    List<DoctorResponse> findDoctorsBySpecialty(@Param("specialty") String specialty);
}