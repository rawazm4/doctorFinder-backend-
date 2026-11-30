package com.doctorfinder.service;

import com.doctorfinder.model.Appointment;
import com.doctorfinder.model.Role;
import com.doctorfinder.repository.enumeration.AppointmentStatus;
import com.doctorfinder.responses.AppointmentResponse;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public interface AppointmentService {

    List<Appointment> findByDoctorId(Long doctorId);
    List<Appointment> getAppointmentsByPatientId(Long patientId);
    List<Appointment> getAppointmentsByDoctorIdAndPatientId(Long doctorId, Long patientId);
    List<Appointment> getAppointmentsByDoctorIdAndStartTime(Long doctorId, LocalDateTime startTime);
    List<Appointment> getAppointmentsByPatientIdAndStartTime(Long patientId, LocalDateTime startTime);
    List<Appointment> getAppointmentsByDoctorIdAndStartTimeBetween(Long doctorId, LocalDateTime startDate, LocalDateTime endDate);
    List<Appointment> getAppointmentsByPatientIdAndStartTimeBetween(Long patientId, LocalDateTime startDate, LocalDateTime endDate);
    List<Appointment> getAppointmentsByDoctorIdAndPatientIdAndStartTimeBetween(Long doctorId, Long patientId, LocalDateTime startDate, LocalDateTime endDate);
    List<Appointment> getAppointmentsByDoctorIdAndStartTimeAfter(Long doctorId, LocalDateTime startTime);
    List<Appointment> getAppointmentsByPatientIdAndStartTimeAfter(Long patientId, LocalDateTime startTime);
    List<Appointment> getAppointmentsByDoctorIdAndStartTimeBefore(Long doctorId, LocalDateTime startTime);
    List<Appointment> getAppointmentsByPatientIdAndStartTimeBefore(Long patientId, LocalDateTime startTime);
    List<Appointment> getAppointmentsByDoctorIdAndStartTimeBetweenAndStatus(Long doctorId, LocalDateTime startDate, LocalDateTime endDate, String status);
    List<Appointment> getAppointmentsByPatientIdAndStartTimeBetweenAndStatus(Long patientId, LocalDateTime startDate, LocalDateTime endDate, String status);
    List<Appointment> getAppointmentsByDoctorIdAndPatientIdAndStartTimeBetweenAndStatus(Long doctorId, Long patientId, LocalDateTime startDate, LocalDateTime endDate, String status);
    List<Appointment> getAppointmentsByDoctorIdAndStartTimeBetweenAndStatusNot(Long doctorId, LocalDateTime startDate, LocalDateTime endDate, String status);
    List<Appointment> getAppointmentsByPatientIdAndStartTimeBetweenAndStatusNot(Long patientId, LocalDateTime startDate, LocalDateTime endDate, String status);
    List<Appointment> getAppointmentsByDoctorIdAndPatientIdAndStartTimeBetweenAndStatusNot(Long doctorId, Long patientId, LocalDateTime startDate, LocalDateTime endDate, String status);
    AppointmentResponse createAppointment(Long doctorId, Long userId, String date, String time, String reason);
    AppointmentResponse updateAppointment(Long appointmentId, String date, String time, String reason, Long currentUserId, Set<Role> roles);
    AppointmentResponse updateAppointmentStatus(Long appointmentId, Long doctorId, AppointmentStatus status, String rejectionReason, String newDate, String newTime, Set<Role> roles);
    AppointmentResponse updateAppointmentDateTime(Long appointmentId, String date, String time, Long currentUserId);
    List<AppointmentResponse> getPendingAppointmentsForDoctor(Long doctorId);
    List<AppointmentResponse> getApprovedAppointmentsForDoctor(Long doctorId);
    List<AppointmentResponse> getRejectedAppointmentsForDoctor(Long doctorId);
    List<AppointmentResponse> getPendingAppointmentsForPatient(Long userId);
    List<AppointmentResponse> getApprovedAppointmentsForPatient(Long userId);
    List<AppointmentResponse> getRejectedAppointmentsForPatient(Long userId);
    List<AppointmentResponse> findAllAppointmentsForAdmin();
    Appointment saveAppointment(Appointment appointment);
    Appointment getAppointmentById(Long appointmentId);
    AppointmentResponse cancelAppointment(Long appointmentId, Long patientId);
    void deleteAppointment(Long appointmentId);
    void deleteByDoctorId(Long doctorId);
    boolean existsById(Long appointmentId);

}
