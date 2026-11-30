package com.doctorfinder.repository;

import com.doctorfinder.model.Appointment;
import org.springframework.data.repository.CrudRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends CrudRepository<Appointment, Long>, AppointmentRepositoryCustom {

    // Query by Doctor ID and Patient ID
    List<Appointment> findByDoctorId(Long doctorId);
    List<Appointment> findByPatientId(Long patientId);
    List<Appointment> findByDoctorIdAndPatientId(Long doctorId, Long patientId);

    void deleteByDoctorId(Long doctorId);

    // Query by Start Time (instead of 'Date')
    List<Appointment> findByDoctorIdAndStartTime(Long doctorId, LocalDateTime startTime);
    List<Appointment> findByPatientIdAndStartTime(Long patientId, LocalDateTime startTime);
    List<Appointment> findByDoctorIdAndStartTimeBetween(Long doctorId, LocalDateTime startDate, LocalDateTime endDate);
    List<Appointment> findByPatientIdAndStartTimeBetween(Long patientId, LocalDateTime startDate, LocalDateTime endDate);
    List<Appointment> findByDoctorIdAndPatientIdAndStartTimeBetween(Long doctorId, Long patientId, LocalDateTime startDate, LocalDateTime endDate);

    // Query for future/past appointments
    List<Appointment> findByDoctorIdAndStartTimeAfter(Long doctorId, LocalDateTime startTime);
    List<Appointment> findByPatientIdAndStartTimeAfter(Long patientId, LocalDateTime startTime);
    List<Appointment> findByDoctorIdAndStartTimeBefore(Long doctorId, LocalDateTime startTime);
    List<Appointment> findByPatientIdAndStartTimeBefore(Long patientId, LocalDateTime startTime);

    // Query by Status
    List<Appointment> findByDoctorIdAndStartTimeBetweenAndStatus(Long doctorId, LocalDateTime startDate, LocalDateTime endDate, String status);
    List<Appointment> findByPatientIdAndStartTimeBetweenAndStatus(Long patientId, LocalDateTime startDate, LocalDateTime endDate, String status);
    List<Appointment> findByDoctorIdAndPatientIdAndStartTimeBetweenAndStatus(Long doctorId, Long patientId, LocalDateTime startDate, LocalDateTime endDate, String status);

    // Query by Status NOT equal
    List<Appointment> findByDoctorIdAndStartTimeBetweenAndStatusNot(Long doctorId, LocalDateTime startDate, LocalDateTime endDate, String status);
    List<Appointment> findByPatientIdAndStartTimeBetweenAndStatusNot(Long patientId, LocalDateTime startDate, LocalDateTime endDate, String status);
}
