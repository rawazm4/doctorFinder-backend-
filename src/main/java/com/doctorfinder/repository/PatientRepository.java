package com.doctorfinder.repository;

import com.doctorfinder.model.User;
import com.doctorfinder.responses.PatientProfileResponse;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface PatientRepository extends CrudRepository<User, Long>, PatientRepositoryCustom {
    Optional<User> findByEmail(String email);
    Optional<User> findUserById(Long id);

    @Query("SELECT new com.doctorfinder.responses.PatientProfileResponse(" +
            "p.id, p.firstName, p.lastName, p.email, p.phoneNumber, " +
            "p.province, p.age, p.gender, p.profilePicture) " +
            "FROM User p JOIN p.roles r " +
            "WHERE r.name = 'PATIENT'")
    List<PatientProfileResponse> findAllPatients();


}
