package com.doctorfinder.repository;

import com.doctorfinder.model.User;
import com.doctorfinder.responses.AdminDoctorResponse;
import com.doctorfinder.responses.DoctorResponse;
import com.doctorfinder.responses.PatientProfileResponse;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AdminRepository extends CrudRepository<User, Long>, AdminRepositoryCustom {

    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = 'ADMIN'")
    List<User> findAllAdmins();

    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = 'ADMIN' AND u.email = :email")
    User findAdminByEmail(@Param("email") String email);

    @Query("SELECT new com.doctorfinder.responses.AdminDoctorResponse(" +
            "d.id, d.specialization, d.practiceName, d.practiceAddress, d.city, " +
            "d.rating, d.clinicHours, d.phoneNumber, d.latitude, d.longitude, d.banner, d.age, " +
            "d.user.id, d.user.email, d.user.firstName, d.user.lastName, d.user.profilePicture, d.user.enabled, d.user.locked, 'DOCTOR', d.user.gender, d.user.province) " +
            "FROM Doctor d WHERE d.id = :id")
    Optional<AdminDoctorResponse> findDoctorById(@Param("id") Long id);

    @Query("SELECT new com.doctorfinder.responses.PatientProfileResponse(" +
            "p.id, p.firstName, p.lastName, p.email, p.phoneNumber, " +
            "p.province, p.age, p.gender, p.profilePicture) " +
            "FROM User p WHERE p.id = :id")
    Optional<PatientProfileResponse> findPatientById(@Param("id") Long id);
}