package com.doctorfinder.repository;

import com.doctorfinder.responses.PatientProfileResponse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class PatientRepositoryImpl implements PatientRepositoryCustom {
    private static final Logger logger = LoggerFactory.getLogger(UserRepositoryImpl.class);

    @PersistenceContext(unitName = "entityManagerFactory")
    private EntityManager entityManager;

    private final PatientRepository patientRepository;

    public PatientRepositoryImpl(@Lazy PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Transactional
    @Override
    public void updatePatientProfile(Long patientId, String firstName, String lastName,
                                     String email, String phoneNumber, String province,
                                     Integer age, String gender, String profilePicture) {
        String updateSql = """
                    UPDATE users 
                       SET first_name = :firstName, 
                           last_name = :lastName, 
                           email = :email, 
                           phone_number = :phoneNumber, 
                           province = :province, 
                           age = :age, 
                           gender = :gender, 
                           profile_picture = :profilePicture
                     WHERE id = :patientId
                """;

        Query updateQuery = entityManager.createNativeQuery(updateSql);
        updateQuery.setParameter("firstName", firstName);
        updateQuery.setParameter("lastName", lastName);
        updateQuery.setParameter("email", email);
        updateQuery.setParameter("phoneNumber", phoneNumber);
        updateQuery.setParameter("province", province);
        updateQuery.setParameter("age", age);
        updateQuery.setParameter("gender", gender);
        updateQuery.setParameter("profilePicture", profilePicture);
        updateQuery.setParameter("patientId", patientId);

        updateQuery.executeUpdate();
    }

    @Transactional
    @Override
    public Optional<PatientProfileResponse> getPatientProfile(Long patientId) {
        String sql = """
                    SELECT id, first_name, last_name, email, phone_number, province, age, gender, profile_picture
                    FROM users
                    WHERE id = :patientId
                """;

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("patientId", patientId);

        try {
            Object[] result = (Object[]) query.getSingleResult();
            PatientProfileResponse response = new PatientProfileResponse();
            response.setId(((Number) result[0]).longValue());
            response.setFirstName((String) result[1]);
            response.setLastName((String) result[2]);
            response.setEmail((String) result[3]);
            response.setPhoneNumber((String) result[4]);
            response.setProvince((String) result[5]);
            response.setAge(result[6] != null ? ((Number) result[6]).intValue() : null);
            response.setGender((String) result[7]);
            response.setProfilePicture((String) result[8]);
            return Optional.of(response);
        }
        catch (Exception e) {
            logger.error("Error during getPatientProfile: ", e);
            return Optional.empty();
        }
    }
}
