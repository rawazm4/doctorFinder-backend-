package com.doctorfinder.repository;

import com.doctorfinder.request.DoctorSearchRequest;
import com.doctorfinder.responses.DoctorResponse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class DoctorRepositoryImpl implements DoctorRepositoryCustom {
    private static final Logger logger = LoggerFactory.getLogger(DoctorRepositoryImpl.class);

    @PersistenceContext(unitName = "entityManagerFactory")
    private EntityManager entityManager;

    @Override
    @Transactional
    public List<DoctorResponse> searchDoctors(DoctorSearchRequest c) {
        // 1) Build the base SQL in the exact column order we unpack below
        StringBuilder sql = new StringBuilder("""
        SELECT
          d.id,
          d.specialization,
          d.practice_name,
          d.practice_address,
          d.city,
          d.rating,
          d.clinic_hours,
          d.latitude,
          d.longitude,
          d.banner,
          d.age,
          u.gender,
          d.phone_number,
          u.profile_picture,
          u.id       AS user_id,
          u.email,
          u.first_name,
          u.last_name
        FROM doctors d
        JOIN users u ON d.I_USER = u.id
        WHERE 1=1
        """);

        // 2) Collect parameters and append WHERE clauses
        List<Object> params = new ArrayList<>();

        if (c.getPracticeName() != null) {
            sql.append(" AND LOWER(d.practice_name) LIKE LOWER(CONCAT('%',?").append(params.size()+1).append(",'%'))");
            params.add(c.getPracticeName());
        }
        if (c.getSpecialization() != null) {
            sql.append(" AND d.specialization = ?").append(params.size()+1);
            params.add(c.getSpecialization());
        }
        if (c.getClinicHours() != null) {
            sql.append(" AND d.clinic_hours = ?").append(params.size()+1);
            params.add(c.getClinicHours());
        }
        if (c.getCity() != null) {
            sql.append(" AND d.city = ?").append(params.size()+1);
            params.add(c.getCity());
        }
        if (c.getAge() != null) {
            sql.append(" AND d.age = ?").append(params.size()+1);
            params.add(c.getAge());
        }
        if (c.getRating() != null) {
            sql.append(" AND d.rating = ?").append(params.size()+1);
            params.add(c.getRating());
        }
        if (c.getGender() != null) {
            sql.append(" AND u.gender = ?").append(params.size()+1);
            params.add(c.getGender());
        }
        if (c.getName() != null) {
            sql.append(" AND LOWER(CONCAT(u.first_name, ' ', u.last_name)) LIKE LOWER(CONCAT('%',?").append(params.size()+1).append(",'%'))");
            params.add(c.getName());
        }

        try {
            Query q = entityManager.createNativeQuery(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                q.setParameter(i+1, params.get(i));
            }

            @SuppressWarnings("unchecked")
            List<Object[]> rows = q.getResultList();

            return rows.stream().map(row -> {
                DoctorResponse r = new DoctorResponse();
                r.setId(((Number) row[0]).longValue());
                r.setSpecialization((String) row[1]);
                r.setPracticeName((String) row[2]);
                r.setPracticeAddress((String) row[3]);
                r.setCity((String) row[4]);
                r.setRating(row[5] != null ? ((Number) row[5]).intValue() : null);
                r.setClinicHours((String) row[6]);
                r.setLatitude(row[7] != null ? ((Number) row[7]).doubleValue() : null);
                r.setLongitude(row[8] != null ? ((Number) row[8]).doubleValue() : null);
                r.setBanner((String) row[9]);
                r.setAge(row[10] != null ? ((Number) row[10]).intValue() : null);
                r.setGender((String) row[11]);
                r.setPhoneNumber((String) row[12]);

                DoctorResponse.UserPublicResponse u = new DoctorResponse.UserPublicResponse();
                u.setProfilePicture((String) row[13]);
                u.setId(((Number) row[14]).longValue());
                u.setEmail((String) row[15]);
                u.setFirstName((String) row[16]);
                u.setLastName((String) row[17]);
                r.setUser(u);

                return r;
            }).collect(Collectors.toList());

        } catch (Exception ex) {
            logger.error("searchDoctors failed", ex);
            throw new RuntimeException("Error searching doctors", ex);
        }
    }

    @Transactional
    @Override
    public List<DoctorResponse> findAllDoctorsWithUserDetails() {
        String sql = """
                SELECT d.id, d.specialization, d.practice_name, d.practice_address, d.city, d.rating, d.clinic_hours,
                       d.latitude, d.longitude, d.banner, d.age, u.gender, d.phone_number,
                       u.id AS user_id, u.email, u.first_name, u.last_name, u.profile_picture
                FROM doctors d
                JOIN users u ON d.I_USER = u.id
                """;

        try {
            Query query = entityManager.createNativeQuery(sql);
            List<Object[]> results = query.getResultList();

            return results.stream().map(row -> {
                DoctorResponse response =new DoctorResponse();
                response.setId(((Number) row[0]).longValue());
                response.setSpecialization((String) row[1]);
                response.setPracticeName((String) row[2]);
                response.setPracticeAddress((String) row[3]);
                response.setCity((String) row[4]);
                response.setRating(row[5] != null ? ((Number) row[5]).intValue() : null);
                response.setClinicHours((String) row[6]);
                response.setLatitude((Double) row[7]);
                response.setLongitude((Double) row[8]);
                response.setBanner((String) row[9]);
                response.setAge(row[10] != null ? ((Number) row[10]).intValue() : null);
                response.setGender((String) row[11]);
                response.setPhoneNumber((String) row[12]);

                DoctorResponse.UserPublicResponse userResponse = new DoctorResponse.UserPublicResponse();
                userResponse.setId(((Number) row[13]).longValue());
                userResponse.setEmail((String) row[14]);
                userResponse.setFirstName((String) row[15]);
                userResponse.setLastName((String) row[16]);
                userResponse.setProfilePicture((String) row[17]);

                response.setUser(userResponse);
                return response;
            }).collect(Collectors.toList());
        } catch (Exception e) {
            logger.error("Error during findAllDoctorsWithUserDetails: ", e);
            throw new RuntimeException("Error retrieving doctor details", e);
        }
    }
}