package com.doctorfinder.repository;

import com.doctorfinder.exception.SlotUnavailableException;
import com.doctorfinder.model.Role;
import com.doctorfinder.repository.enumeration.AppointmentStatus;
import com.doctorfinder.responses.AppointmentResponse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class AppointmentRepositoryImpl implements AppointmentRepositoryCustom {

    private static final Logger logger = LoggerFactory.getLogger(AppointmentRepositoryImpl.class);

    @PersistenceContext(unitName = "entityManagerFactory")
    private EntityManager entityManager;

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;

    public AppointmentRepositoryImpl(UserRepository userRepository, DoctorRepository doctorRepository) {
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
    }

    // --------------------------
    // CRUD Methods
    // --------------------------

    @Transactional
    @Override
    public AppointmentResponse createAppointment(Long doctorId, Long userId, String date, String time, String description) {
        ensureSlotIsFree(doctorId, date, time, null);

        String insertSql = """
            INSERT INTO appointments (start_time, end_time, description, status, I_USER, I_DOCTOR)
            VALUES (
                STR_TO_DATE(CONCAT(:date, ' ', :time), '%Y-%m-%d %H:%i:%s'),
                DATE_ADD(STR_TO_DATE(CONCAT(:date, ' ', :time), '%Y-%m-%d %H:%i:%s'), INTERVAL 30 MINUTE),
                :description, 'PENDING', :userId, :doctorId
            )
        """;

        int affected = entityManager.createNativeQuery(insertSql)
                .setParameter("date", date)
                .setParameter("time", time)
                .setParameter("description", description)
                .setParameter("userId", userId)
                .setParameter("doctorId", doctorId)
                .executeUpdate();

        if (affected == 0) {
            throw new RuntimeException("Failed to create appointment");
        }

        Long appointmentId = ((Number) entityManager.createNativeQuery("SELECT LAST_INSERT_ID()")
                .getSingleResult()).longValue();

        return fetchAppointmentResponse(appointmentId);
    }

    @Transactional
    @Override
    public AppointmentResponse updateAppointment(Long appointmentId, String date, String time, String description, Long currentUserId, Set<Role> roles) {
        boolean isAdmin = isAdmin(roles);
        if (!isAdmin){
            isUserAppointmentOwner(appointmentId, currentUserId);
        }
        ensureSlotIsFree(findDoctorId(appointmentId), date, time, appointmentId);

        String updateSql = """
        UPDATE appointments
        SET start_time = STR_TO_DATE(CONCAT(:date, ' ', :time), '%Y-%m-%d %H:%i:%s'),
            end_time = DATE_ADD(STR_TO_DATE(CONCAT(:date, ' ', :time), '%Y-%m-%d %H:%i:%s'), INTERVAL 30 MINUTE),
            description = :description
        WHERE id = :appointmentId
        AND status IN ('PENDING', 'APPROVED')
        AND (I_USER = :currentUserId or :isAdmin)
    """;

        int affected = entityManager.createNativeQuery(updateSql)
                .setParameter("date", date)
                .setParameter("time", time)
                .setParameter("description", description)
                .setParameter("appointmentId", appointmentId)
                .setParameter("currentUserId", currentUserId)
                .setParameter("isAdmin", isAdmin)
                .executeUpdate();

        if (affected == 0) {
            throw new RuntimeException("Failed to update: Appointment not found or you are not authorized.");
        }

        return fetchAppointmentResponse(appointmentId);
    }



    @Transactional
    @Override
    public void deleteAppointment(Long appointmentId) {
        String sql = "DELETE FROM appointments WHERE id = :appointmentId";
        int deletedCount = entityManager.createNativeQuery(sql)
                .setParameter("appointmentId", appointmentId)
                .executeUpdate();

        if (deletedCount == 0) {
            throw new RuntimeException("Appointment not found with ID: " + appointmentId);
        }
    }

    // --------------------------
    // Appointment Status Methods
    // --------------------------

    @Transactional
    @Override
    public AppointmentResponse updateAppointmentStatus(Long appointmentId, Long doctorId, AppointmentStatus status,
                                                       String rejectionReason, String newDate, String newTime, Set<Role> roles) {
        boolean isAdmin = isAdmin(roles);

        if (!isAdmin) {
            isDoctorAppointmentOwner(appointmentId, doctorId);
        }

        // Fetch current status.
        String fetchCurrentStatusSql;
        if (isAdmin) {
            fetchCurrentStatusSql = "SELECT status FROM appointments WHERE id = :appointmentId";
        } else {
            fetchCurrentStatusSql = "SELECT status FROM appointments WHERE id = :appointmentId AND I_DOCTOR = :doctorId";
        }
        var fetchQuery = entityManager.createNativeQuery(fetchCurrentStatusSql)
                .setParameter("appointmentId", appointmentId);
        if (!isAdmin) {
            fetchQuery.setParameter("doctorId", doctorId);
        }
        String currentStatus = (String) fetchQuery.getSingleResult();

        if (currentStatus.equals(AppointmentStatus.CANCELLED.name())) {
            throw new RuntimeException("Cancelled appointments cannot be changed.");
        }
        if (currentStatus.equals(AppointmentStatus.REJECTED.name()) && status == AppointmentStatus.APPROVED) {
            throw new RuntimeException("Rejected appointments cannot be re-approved.");
        }
        if ((currentStatus.equals(AppointmentStatus.APPROVED.name()) || currentStatus.equals(AppointmentStatus.REJECTED.name()))
                && status == AppointmentStatus.PENDING) {
            throw new RuntimeException("Approved or rejected appointments cannot be returned to pending.");
        }

        String updateSql;
        if (status == AppointmentStatus.REJECTED) {
            updateSql = "UPDATE appointments SET status = :status, confirmation_time = NOW(), rejection_reason = :rejectionReason " +
                    "WHERE id = :appointmentId";
            if (!isAdmin) {
                updateSql += " AND I_DOCTOR = :doctorId";
            }
        } else if (newDate != null && newTime != null) {
            ensureSlotIsFree(findDoctorId(appointmentId), newDate, newTime, appointmentId);
            updateSql = "UPDATE appointments SET status = :status, confirmation_time = NOW(), " +
                    "start_time = STR_TO_DATE(CONCAT(:newDate, ' ', :newTime), '%Y-%m-%d %H:%i:%s'), " +
                    "end_time = DATE_ADD(STR_TO_DATE(CONCAT(:newDate, ' ', :newTime), '%Y-%m-%d %H:%i:%s'), INTERVAL 30 MINUTE) " +
                    "WHERE id = :appointmentId";
            if (!isAdmin) {
                updateSql += " AND I_DOCTOR = :doctorId";
            }
        } else {
            updateSql = "UPDATE appointments SET status = :status, confirmation_time = NOW() " +
                    "WHERE id = :appointmentId";
            if (!isAdmin) {
                updateSql += " AND I_DOCTOR = :doctorId";
            }
        }

        var query = entityManager.createNativeQuery(updateSql)
                .setParameter("appointmentId", appointmentId)
                .setParameter("status", status.name());
        if (!isAdmin) {
            query.setParameter("doctorId", doctorId);
        }
        if (status == AppointmentStatus.REJECTED) {
            query.setParameter("rejectionReason", rejectionReason);
        } else if (newDate != null && newTime != null) {
            query.setParameter("newDate", newDate)
                    .setParameter("newTime", newTime);
        }

        int affected = query.executeUpdate();
        if (affected == 0) {
            throw new RuntimeException("Appointment update failed.");
        }
        return fetchAppointmentResponse(appointmentId);
    }


    @Transactional
    @Override
    public AppointmentResponse updateAppointmentDateTime(Long appointmentId, String newDate, String newTime, Long doctorId) {
        ensureSlotIsFree(findDoctorId(appointmentId), newDate, newTime, appointmentId);

        String updateSql = """
        UPDATE appointments
        SET start_time = STR_TO_DATE(CONCAT(:newDate, ' ', :newTime), '%Y-%m-%d %H:%i:%s'),
            end_time = DATE_ADD(STR_TO_DATE(CONCAT(:newDate, ' ', :newTime), '%Y-%m-%d %H:%i:%s'), INTERVAL 30 MINUTE)
        WHERE id = :appointmentId
        AND status IN ('PENDING', 'APPROVED')
        """;

        if (doctorId != null) {
            updateSql += " AND I_DOCTOR = :doctorId";
        }

        var query = entityManager.createNativeQuery(updateSql)
                .setParameter("newDate", newDate)
                .setParameter("newTime", newTime)
                .setParameter("appointmentId", appointmentId);

        if (doctorId != null) {
            query.setParameter("doctorId", doctorId);
        }

        int affected = query.executeUpdate();

        if (affected == 0) {
            if (doctorId != null) {
                throw new RuntimeException("Appointment update failed. You are not authorized to update this appointment.");
            } else {
                throw new RuntimeException("Failed to update appointment date/time or appointment not found.");
            }
        }
        return fetchAppointmentResponse(appointmentId);
    }

    @Transactional
    @Override
    public AppointmentResponse cancelAppointment(Long appointmentId, Long patientId) {
        int affected = entityManager.createNativeQuery("""
            UPDATE appointments SET status = 'CANCELLED'
            WHERE id = :appointmentId AND I_USER = :patientId AND status IN ('PENDING', 'APPROVED')
        """)
                .setParameter("appointmentId", appointmentId)
                .setParameter("patientId", patientId)
                .executeUpdate();

        if (affected == 0) {
            throw new RuntimeException("Appointment not found or it can no longer be cancelled.");
        }
        return fetchAppointmentResponse(appointmentId);
    }

    // --------------------------
    // Retrieval Methods
    // --------------------------

    @Override
    public List<AppointmentResponse> getPendingAppointmentsForDoctor(Long doctorId) {
        return getAppointmentsByStatus(doctorId, "I_DOCTOR", "PENDING", true);
    }

    @Override
    public List<AppointmentResponse> getApprovedAppointmentsForDoctor(Long doctorId) {
        return getAppointmentsByStatus(doctorId, "I_DOCTOR", "APPROVED", true);
    }

    @Override
    public List<AppointmentResponse> getRejectedAppointmentsForDoctor(Long doctorId) {
        return getAppointmentsByStatus(doctorId, "I_DOCTOR", "REJECTED", true);
    }


    @Override
    public List<AppointmentResponse> getPendingAppointmentsForPatient(Long patientId) {
        return getAppointmentsByStatus(patientId, "I_USER", "PENDING", false);
    }

    @Override
    public List<AppointmentResponse> getApprovedAppointmentsForPatient(Long patientId) {
        return getAppointmentsByStatus(patientId, "I_USER", "APPROVED", false);
    }

    @Override
    public List<AppointmentResponse> getRejectedAppointmentsForPatient(Long patientId) {
        return getAppointmentsByStatus(patientId, "I_USER", "REJECTED", false);
    }


    @Override
    public List<AppointmentResponse> findAllAppointmentsForDoctor(Long doctorId) {
        return null;
    }

    @Override
    public List<AppointmentResponse> findAllAppointmentsForUser(Long userId) {
        return null;
    }

    @Override
    public List<AppointmentResponse> findAllAppointmentsForAdmin() {
        String sql = """
            SELECT a.id,
                   DATE_FORMAT(a.start_time, '%Y-%m-%d') as date,
                   DATE_FORMAT(a.start_time, '%H:%i:%s') as time,
                   a.description,
                   a.status,
                   DATE_FORMAT(a.confirmation_time, '%Y-%m-%d %H:%i:%s') as confirmationTime,
                   a.rejection_reason,
                   (SELECT CONCAT(u.first_name, ' ', u.last_name)
                    FROM users u
                    WHERE u.id = (SELECT I_USER FROM doctors d WHERE d.id = a.I_DOCTOR)) as doctorName,
                   (SELECT d.specialization
                    FROM doctors d
                    WHERE d.id = a.I_DOCTOR) as doctorSpecialization,
                   (SELECT u.email
                    FROM users u
                    WHERE u.id = (SELECT I_USER FROM doctors d WHERE d.id = a.I_DOCTOR)) as doctorEmail,
                   (SELECT CONCAT(u.first_name, ' ', u.last_name)
                    FROM users u
                    WHERE u.id = a.I_USER) as patientName,
                   (SELECT u.email
                    FROM users u
                    WHERE u.id = a.I_USER) as patientEmail,
                   (SELECT d.phone_number
                    FROM doctors d
                    WHERE d.id = a.I_DOCTOR) as doctorPhoneNumber,
                   (SELECT u.phone_number
                    FROM users u
                    WHERE u.id = a.I_USER) as patientPhoneNumber
            FROM appointments a
        """;

        List<Object[]> results = entityManager.createNativeQuery(sql)
                .getResultList();

        if (results.isEmpty()) {
            return Collections.emptyList();
        }

        return results.stream()
                .map(this::convertToAppointmentResponseForAdmin)
                .collect(Collectors.toList());
    }

    // --------------------------
    // Helper Methods
    // --------------------------

    private Long findDoctorId(Long appointmentId) {
        List<?> ids = entityManager.createNativeQuery("SELECT I_DOCTOR FROM appointments WHERE id = :appointmentId")
                .setParameter("appointmentId", appointmentId)
                .getResultList();
        if (ids.isEmpty()) {
            throw new RuntimeException("Appointment not found with ID: " + appointmentId);
        }
        return ((Number) ids.get(0)).longValue();
    }

    /**
     * Throws if the doctor already has a pending or approved appointment overlapping the 30 minutes
     * from the given start. The doctor row is locked first, so simultaneous bookings run one at a time.
     */
    private void ensureSlotIsFree(Long doctorId, String date, String time, Long ignoredAppointmentId) {
        boolean doctorExists = !entityManager.createNativeQuery("SELECT id FROM doctors WHERE id = :doctorId FOR UPDATE")
                .setParameter("doctorId", doctorId)
                .getResultList().isEmpty();
        if (!doctorExists) {
            throw new RuntimeException("Doctor not found with ID: " + doctorId);
        }

        // FOR UPDATE also reads the latest committed rows instead of this transaction's snapshot
        boolean taken = !entityManager.createNativeQuery("""
            SELECT id FROM appointments
            WHERE I_DOCTOR = :doctorId
              AND id <> :ignoredId
              AND status IN ('PENDING', 'APPROVED')
              AND start_time < DATE_ADD(STR_TO_DATE(CONCAT(:date, ' ', :time), '%Y-%m-%d %H:%i:%s'), INTERVAL 30 MINUTE)
              AND end_time > STR_TO_DATE(CONCAT(:date, ' ', :time), '%Y-%m-%d %H:%i:%s')
            FOR UPDATE
        """)
                .setParameter("doctorId", doctorId)
                .setParameter("ignoredId", ignoredAppointmentId != null ? ignoredAppointmentId : 0L)
                .setParameter("date", date)
                .setParameter("time", time)
                .getResultList().isEmpty();
        if (taken) {
            throw new SlotUnavailableException();
        }
    }

    private AppointmentResponse fetchAppointmentResponse(Long appointmentId) {
        String selectSql = """
            SELECT a.id,
                   DATE_FORMAT(a.start_time, '%Y-%m-%d') as date,
                   DATE_FORMAT(a.start_time, '%H:%i:%s') as time,
                   a.description,
                   a.status,
                   DATE_FORMAT(a.confirmation_time, '%Y-%m-%d %H:%i:%s') as confirmationTime,
                   a.rejection_reason,
                   (SELECT CONCAT(u.first_name, ' ', u.last_name)
                    FROM users u
                    WHERE u.id = (SELECT I_USER FROM doctors d WHERE d.id = a.I_DOCTOR)) as doctorName,
                   (SELECT d.specialization
                    FROM doctors d
                    WHERE d.id = a.I_DOCTOR) as doctorSpecialization,
                   (SELECT u.email
                    FROM users u
                    WHERE u.id = (SELECT I_USER FROM doctors d WHERE d.id = a.I_DOCTOR)) as doctorEmail,
                   (SELECT CONCAT(u.first_name, ' ', u.last_name)
                    FROM users u
                    WHERE u.id = a.I_USER) as patientName,
                   (SELECT u.email
                    FROM users u
                    WHERE u.id = a.I_USER) as patientEmail,
                   (SELECT d.phone_number
                    FROM doctors d
                    WHERE d.id = a.I_DOCTOR) as doctorPhoneNumber,
                   (SELECT u.phone_number
                    FROM users u
                    WHERE u.id = a.I_USER) as patientPhoneNumber
            FROM appointments a
            WHERE a.id = :appointmentId
        """;

        Object[] result = (Object[]) entityManager.createNativeQuery(selectSql)
                .setParameter("appointmentId", appointmentId)
                .getSingleResult();

        return getAppointmentResponse(result);
    }

    /**
     * Helper method to convert a row from a multi-row SELECT query into an AppointmentResponse.
     */

    private AppointmentResponse convertToAppointmentResponseForAdmin(Object[] row) {
        return getAppointmentResponse(row);
    }

    private AppointmentResponse getAppointmentResponse(Object[] row) {
        // Map all columns including the new rejectionReason (index 6)
        AppointmentStatus status = AppointmentStatus.valueOf((String) row[4]);
        String confirmationTime = row[5] != null ? (String) row[5] : null;
        String rejectionReason = status == AppointmentStatus.REJECTED ? (String) row[6] : null;
        return new AppointmentResponse(
                ((Number) row[0]).longValue(),   // id
                (String) row[1],                 // date
                (String) row[2],                 // time
                (String) row[3],                 // description
                status,
                confirmationTime,
                rejectionReason,
                (String) row[7],                 // doctorName
                (String) row[8],                 // doctorSpecialization
                (String) row[9],                 // doctorEmail
                (String) row[10],                // patientName
                (String) row[11],                // patientEmail
                (String) row[12],                // doctorPhoneNumber
                (String) row[13]                 // patientPhoneNumber
        );
    }

    private AppointmentResponse convertToAppointmentResponseForDoctor(Object[] row) {
        AppointmentStatus status = AppointmentStatus.valueOf((String) row[4]);
        String confirmationTime = row[5] != null ? (String) row[5] : null;
        String rejectionReason = status == AppointmentStatus.REJECTED ? (String) row[6] : null;
        return new AppointmentResponse(
                ((Number) row[0]).longValue(),
                (String) row[1],
                (String) row[2],
                (String) row[3],
                status,
                confirmationTime,
                rejectionReason,
                (String) row[7],         // doctorName
                (String) row[8],         // doctorSpecialization
                (String) row[9],         // doctorEmail
                (String) row[10],        // patientName
                (String) row[11],        // patientEmail
                null,                    // Hide doctor's phone number for doctor view
                (String) row[13]         // patientPhoneNumber
        );
    }

    private AppointmentResponse convertToAppointmentResponseForPatient(Object[] row) {
        AppointmentStatus status = AppointmentStatus.valueOf((String) row[4]);
        String confirmationTime = row[5] != null ? (String) row[5] : null;
        String rejectionReason = status == AppointmentStatus.REJECTED ? (String) row[6] : null;
        // Only show doctor contact info if the appointment is approved
        String doctorEmail = status == AppointmentStatus.APPROVED ? (String) row[9] : null;
        String doctorPhoneNumber = status == AppointmentStatus.APPROVED ? (String) row[12] : null;
        return new AppointmentResponse(
                ((Number) row[0]).longValue(),
                (String) row[1],
                (String) row[2],
                (String) row[3],
                status,
                confirmationTime,
                rejectionReason,
                (String) row[7],         // doctorName
                (String) row[8],         // doctorSpecialization
                doctorEmail,             // doctorEmail shown only if approved
                (String) row[10],        // patientName
                (String) row[11],        // patientEmail
                doctorPhoneNumber,       // doctorPhoneNumber shown only if approved
                null                     // Hide patient phone number for patient view
        );
    }

    private List<AppointmentResponse> getAppointmentsByStatus(Long ownerId, String ownerColumn, String status, boolean forDoctor) {
        String sql = """
        SELECT a.id,
               DATE_FORMAT(a.start_time, '%Y-%m-%d') as date,
               DATE_FORMAT(a.start_time, '%H:%i:%s') as time,
               a.description,
               a.status,
               DATE_FORMAT(a.confirmation_time, '%Y-%m-%d %H:%i:%s') as confirmationTime,
               a.rejection_reason,
               (SELECT CONCAT(u.first_name, ' ', u.last_name)
                FROM users u
                WHERE u.id = (SELECT I_USER FROM doctors d WHERE d.id = a.I_DOCTOR)) as doctorName,
               (SELECT d.specialization
                FROM doctors d
                WHERE d.id = a.I_DOCTOR) as doctorSpecialization,
               (SELECT u.email
                FROM users u
                WHERE u.id = (SELECT I_USER FROM doctors d WHERE d.id = a.I_DOCTOR)) as doctorEmail,
               (SELECT CONCAT(u.first_name, ' ', u.last_name)
                FROM users u
                WHERE u.id = a.I_USER) as patientName,
               (SELECT u.email
                FROM users u
                WHERE u.id = a.I_USER) as patientEmail,
               (SELECT d.phone_number
                FROM doctors d
                WHERE d.id = a.I_DOCTOR) as doctorPhoneNumber,
               (SELECT u.phone_number
                FROM users u
                WHERE u.id = a.I_USER) as patientPhoneNumber
        FROM appointments a
        WHERE a.""" + ownerColumn + " = :ownerId AND a.status = :status";

        List<Object[]> results = entityManager.createNativeQuery(sql)
                .setParameter("ownerId", ownerId)
                .setParameter("status", status)
                .getResultList();

        if (results.isEmpty()) {
            return Collections.emptyList();
        }

        return results.stream()
                .map(row -> forDoctor ? convertToAppointmentResponseForDoctor(row)
                        : convertToAppointmentResponseForPatient(row))
                .collect(Collectors.toList());
    }

    @Transactional
    @Override
    public boolean isUserAppointmentOwner(Long appointmentId, Long userId) {
        String sql = "SELECT I_USER FROM appointments WHERE id = :appointmentId";
        Long ownerId = ((Number) entityManager.createNativeQuery(sql)
                .setParameter("appointmentId", appointmentId)
                .getSingleResult()).longValue();

        if (!ownerId.equals(userId)) {
            throw new RuntimeException("You are not authorized to perform this action.");
        }
        return true;
    }
    @Transactional
    @Override
    public boolean isDoctorAppointmentOwner(Long appointmentId, Long doctorId) {
        String sql = "SELECT I_DOCTOR FROM appointments WHERE id = :appointmentId";
        Long ownerId = ((Number) entityManager.createNativeQuery(sql)
                .setParameter("appointmentId", appointmentId)
                .getSingleResult()).longValue();

        if (!ownerId.equals(doctorId)) {
            throw new RuntimeException("You are not authorized to perform this action.");
        }
        return true;
    }

    private boolean isAdmin(Set<Role> roles) {
        return roles.stream().anyMatch(role -> role.getName().equals("ADMIN"));
    }
}
