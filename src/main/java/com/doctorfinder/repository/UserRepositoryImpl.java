package com.doctorfinder.repository;

import com.doctorfinder.responses.PatientProfileResponse;
import com.doctorfinder.responses.UserResponse;
import com.doctorfinder.responses.DoctorResponse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class UserRepositoryImpl implements UserRepositoryCustom {

    private static final Logger logger = LoggerFactory.getLogger(UserRepositoryImpl.class);

    @PersistenceContext(unitName = "entityManagerFactory")
    private EntityManager entityManager;

    private final UserRepository userRepository;

    public UserRepositoryImpl(@Lazy UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    @Override
    public List<UserResponse> findAllUsersWithDetails() {
        String sql = """
            
                SELECT u.id, u.province, u.email, u.first_name, u.last_name, u.gender, u.age, u.phone_number,
                   u.profile_picture, u.verification_code, u.verification_expiration,
                   d.id AS doctor_id, d.specialization, d.practice_name, d.practice_address, d.city, d.clinic_hours,
                   d.phone_number, d.latitude, d.longitude, d.banner, d.age AS doctor_age, d.rating,
                   r.id AS role_id, r.name AS role_name
            FROM users u
            LEFT JOIN doctors d ON u.id = d.i_user
            LEFT JOIN user_roles ur ON u.id = ur.i_user
            LEFT JOIN roles r ON ur.i_role = r.id
            """;

        try {
            Query query = entityManager.createNativeQuery(sql);
            List<Object[]> results = query.getResultList();

            // Group by user id (column 0)
            return results.stream()
                    .collect(Collectors.groupingBy(row -> (Long) row[0]))
                    .entrySet().stream()
                    .map(entry -> {
                        Object[] firstRow = entry.getValue().get(0);
                        UserResponse response = new UserResponse();
                        response.setId(((Number) firstRow[0]).longValue());
                        response.setProvince((String) firstRow[1]);
                        response.setEmail((String) firstRow[2]);
                        response.setFirstName((String) firstRow[3]);
                        response.setLastName((String) firstRow[4]);
                        response.setGender((String) firstRow[5]);
                        response.setAge(firstRow[6] != null ? ((Number) firstRow[6]).intValue() : null);
                        response.setPhoneNumber((String) firstRow[7]);
                        response.setProfilePicture((String) firstRow[8]);

                        Set<UserResponse.RoleResponse> roles = entry.getValue().stream()
                                .filter(row -> row[23] != null)
                                .map(row -> {
                                    UserResponse.RoleResponse role = new UserResponse.RoleResponse();
                                    role.setId(((Number) row[23]).longValue());
                                    role.setName((String) row[24]);
                                    return role;
                                })
                                .collect(Collectors.toSet());
                        response.setRoles(roles.isEmpty() ? null : roles);

                        Set<DoctorResponse> doctors = entry.getValue().stream()
                                .filter(row -> row[11] != null) // If doctor_id exists
                                .map(row -> {
                                    DoctorResponse doctor = new DoctorResponse();
                                    doctor.setId(((Number) row[11]).longValue());
                                    doctor.setSpecialization((String) row[12]);
                                    doctor.setPracticeName((String) row[13]);
                                    doctor.setPracticeAddress((String) row[14]);
                                    doctor.setCity((String) row[15]);
                                    doctor.setClinicHours((String) row[16]);
                                    doctor.setPhoneNumber((String) row[17]);
                                    doctor.setLatitude((Double) row[18]);
                                    doctor.setLongitude((Double) row[19]);
                                    doctor.setBanner((String) row[20]);
                                    doctor.setAge(row[21] != null ? ((Number) row[21]).intValue() : null);
                                    doctor.setRating(row[22] != null ? ((Number) row[22]).intValue() : null);
                                    return doctor;
                                })
                                .collect(Collectors.toSet());
                        response.setDoctors(doctors);

                        return response;
                    })
                    .collect(Collectors.toList());
        } catch (Exception e) {
            logger.error("Error during findAllUsersWithDetails: ", e);
            throw new RuntimeException("Error retrieving user details", e);
        }
    }


}
