package com.doctorfinder.repository;

import com.doctorfinder.model.Doctor;
import com.doctorfinder.model.Role;
import com.doctorfinder.model.User;
import com.doctorfinder.responses.AdminDoctorResponse;
import com.doctorfinder.util.EmailValidator;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class AdminRepositoryImpl implements AdminRepositoryCustom {

    private static final Logger logger = LoggerFactory.getLogger(AdminRepositoryImpl.class);

    @PersistenceContext(unitName = "entityManagerFactory")
    private EntityManager entityManager;

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final RoleRepository roleRepository;
    private final AppointmentRepository appointmentRepository;

    public AdminRepositoryImpl(PasswordEncoder passwordEncoder, UserRepository userRepository,
                               DoctorRepository doctorRepository, RoleRepository roleRepository, AppointmentRepository appointmentRepository) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
        this.roleRepository = roleRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional
    @Override
    public User signupDoctor(User user, String specialization, Integer age, String practiceName, String practiceAddress,
                             String city, String clinicHours, Double latitude, Double longitude,
                             String banner, String phoneNumber, Integer rating) {
        try {
            String userInsertQuery = """
                INSERT INTO users (email, password, first_name, last_name, province, gender, age, profile_picture, phone_number, locked, enabled, created_date)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
            Query query = entityManager.createNativeQuery(userInsertQuery);
            query.setParameter(1, user.getEmail())
                    .setParameter(2, passwordEncoder.encode(user.getPassword()))
                    .setParameter(3, user.getFirstName())
                    .setParameter(4, user.getLastName())
                    .setParameter(5, user.getProvince())
                    .setParameter(6, user.getGender())
                    .setParameter(7, user.getAge())
                    .setParameter(8, user.getProfilePicture())
                    .setParameter(9, user.getPhoneNumber())
                    .setParameter(10, false)
                    .setParameter(11, user.getEnabled())
                    .setParameter(12, LocalDateTime.now())
                    .executeUpdate();

            Long userId = ((Number) entityManager.createNativeQuery("SELECT LAST_INSERT_ID()").getSingleResult()).longValue();
            user.setId(userId);

            Role doctorRole = roleRepository.findByName("DOCTOR");
            if (doctorRole == null) {
                throw new RuntimeException("Role 'Doctor' does not exist");
            }
            user.setRoles(Set.of(doctorRole));

            user = userRepository.save(user);

            String doctorInsertQuery = """
                INSERT INTO doctors (specialization, practice_name, practice_address, city, clinic_hours,
                                     latitude, longitude, banner, age, phone_number, I_USER, rating)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
            Query doctorQuery = entityManager.createNativeQuery(doctorInsertQuery);
            doctorQuery.setParameter(1, specialization)
                    .setParameter(2, practiceName)
                    .setParameter(3, practiceAddress)
                    .setParameter(4, city)
                    .setParameter(5, clinicHours)
                    .setParameter(6, latitude)
                    .setParameter(7, longitude)
                    .setParameter(8, banner)
                    .setParameter(9, user.getAge())
                    .setParameter(10, phoneNumber)
                    .setParameter(11, userId)
                    .setParameter(12, rating)
                    .executeUpdate();
            return user;
        } catch (Exception e) {
            logger.error("Error during signupDoctor: ", e);
            throw new RuntimeException("Error during signupDoctor", e);
        }
    }

    @Transactional
    @Override
    public AdminDoctorResponse updateDoctorProfile(User user, String specialization, Integer age, String practiceName,
                                                   String practiceAddress, String city, String clinicHours, Double latitude,
                                                   Double longitude, String banner, String phoneNumber, Integer rating) {
        try {
            // Update user record
            String updateUserSql = """
            UPDATE users 
            SET first_name = :firstName, 
                last_name = :lastName, 
                profile_picture = :profilePicture,
                email = :email, 
                phone_number = :phoneNumber, 
                province = :province, 
                age = :age, 
                gender = :gender, 
                locked = :locked,
                enabled = :enabled
            WHERE id = :userId
            """;
            Query updateUserQuery = entityManager.createNativeQuery(updateUserSql);
            updateUserQuery.setParameter("firstName", user.getFirstName());
            updateUserQuery.setParameter("lastName", user.getLastName());
            updateUserQuery.setParameter("profilePicture", user.getProfilePicture());
            updateUserQuery.setParameter("email", user.getEmail());
            updateUserQuery.setParameter("phoneNumber", phoneNumber);
            updateUserQuery.setParameter("province", user.getProvince());
            updateUserQuery.setParameter("age", user.getAge());
            updateUserQuery.setParameter("gender", user.getGender());
            updateUserQuery.setParameter("locked", user.getLocked());
            updateUserQuery.setParameter("enabled", user.getEnabled());
            updateUserQuery.setParameter("userId", user.getId());
            updateUserQuery.executeUpdate();

            // Update doctor record
            String updateDoctorSql = """
            UPDATE doctors
            SET specialization = :specialization,
                age = :doctorAge,
                practice_name = :practiceName,
                practice_address = :practiceAddress,
                city = :city,
                clinic_hours = :clinicHours,
                latitude = :latitude,
                longitude = :longitude,
                banner = :banner,
                phone_number = :doctorPhoneNumber,
                rating = :rating
            WHERE id = :doctorId
            """;

            Role doctorRole = roleRepository.findByName("DOCTOR");
            if (doctorRole == null) {
                throw new RuntimeException("Role 'DOCTOR' does not exist");
            }
            user.setRoles(Set.of(doctorRole));
            Long doctorId = doctorRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new RuntimeException("Doctor with id " + user.getId() + " not found"))
                    .getId();

            Query updateDoctorQuery = entityManager.createNativeQuery(updateDoctorSql);
            updateDoctorQuery.setParameter("specialization", specialization);
            updateDoctorQuery.setParameter("doctorAge", age);
            updateDoctorQuery.setParameter("practiceName", practiceName);
            updateDoctorQuery.setParameter("practiceAddress", practiceAddress);
            updateDoctorQuery.setParameter("city", city);
            updateDoctorQuery.setParameter("clinicHours", clinicHours);
            updateDoctorQuery.setParameter("latitude", latitude);
            updateDoctorQuery.setParameter("longitude", longitude);
            updateDoctorQuery.setParameter("banner", banner);
            updateDoctorQuery.setParameter("doctorPhoneNumber", phoneNumber);
            updateDoctorQuery.setParameter("rating", rating);
            updateDoctorQuery.setParameter("doctorId", doctorId);
            updateDoctorQuery.executeUpdate();

            AdminDoctorResponse response = new AdminDoctorResponse();
            response.setId(doctorId);
            response.setSpecialization(specialization);
            response.setPracticeName(practiceName);
            response.setPracticeAddress(practiceAddress);
            response.setCity(city);
            response.setClinicHours(clinicHours);
            response.setLatitude(latitude);
            response.setLongitude(longitude);
            response.setBanner(banner);
            response.setRating(rating);
            response.setAge(age);
            response.setPhoneNumber(phoneNumber);

            AdminDoctorResponse.UserAdminResponse userResponse = new AdminDoctorResponse.UserAdminResponse();
            userResponse.setId(user.getId());
            userResponse.setEmail(user.getEmail());
            userResponse.setFirstName(user.getFirstName());
            userResponse.setLastName(user.getLastName());
            userResponse.setProfilePicture(user.getProfilePicture());
            userResponse.setLocked(user.getLocked());
            userResponse.setEnabled(user.getEnabled());
            userResponse.setGender(user.getGender());
            userResponse.setProvince(user.getProvince());
            userResponse.setRoles("DOCTOR");
            response.setUser(userResponse);

            return response;
        } catch (Exception e) {
            logger.error("Error during updateDoctorProfile: ", e);
            throw new RuntimeException("Error during updateDoctorProfile", e);
        }
    }

    @Transactional
    @Override
    public List<AdminDoctorResponse> findAllDoctorsForAdmin() {
        String sql = """
        SELECT d.id, d.specialization, d.practice_name, d.practice_address, d.city, d.rating, d.clinic_hours,
               d.latitude, d.longitude, d.banner, d.age, d.phone_number, 
               u.id AS user_id, u.email, u.first_name, u.last_name, u.profile_picture, u.locked,
               u.enabled, u.gender, u.province
        FROM doctors d
        JOIN users u ON d.I_USER = u.id
        """;

        try {
            Query query = entityManager.createNativeQuery(sql);
            List<Object[]> results = query.getResultList();

            return results.stream().map(row -> {
                AdminDoctorResponse response = new AdminDoctorResponse();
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
                response.setPhoneNumber((String) row[11]);

                AdminDoctorResponse.UserAdminResponse userResponse = new AdminDoctorResponse.UserAdminResponse();
                userResponse.setId(((Number) row[12]).longValue());
                userResponse.setEmail((String) row[13]);
                userResponse.setFirstName((String) row[14]);
                userResponse.setLastName((String) row[15]);
                userResponse.setProfilePicture((String) row[16]);
                userResponse.setLocked((Boolean) row[17]);
                userResponse.setEnabled((Boolean) row[18]);
                userResponse.setGender((String) row[19]);
                userResponse.setProvince((String) row[20]);
                userResponse.setRoles("DOCTOR");

                response.setUser(userResponse);
                return response;
            }).collect(Collectors.toList());
        } catch (Exception e) {
            logger.error("Error during findAllDoctorsForAdmin: ", e);
            throw new RuntimeException("Error during findAllDoctorsForAdmin", e);
        }
    }

    @Transactional
    @Override
    public void deleteDoctorAccount(Long doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found with ID: " + doctorId));

        User user = doctor.getUser();
        if (user == null) {
            throw new RuntimeException("No associated user found for doctor with ID: " + doctorId);
        }

        appointmentRepository.deleteByDoctorId(doctorId);
        doctorRepository.delete(doctor);
        userRepository.delete(user);
    }

    @Transactional
    @Override
    public void deletePatientAccount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        // Only plain patients: never an admin or a doctor
        if (!user.isOnlyPatient()) {
            throw new RuntimeException("Only patient accounts can be deleted here");
        }

        try {
            userRepository.delete(user);
            logger.info("Successfully deleted user account with user ID: {}", userId);
        } catch (Exception e) {
            logger.error("Error occurred while deleting user account with user ID: {}", userId, e);
            throw new RuntimeException("Failed to delete user account. Please try again later.");
        }
    }
}
