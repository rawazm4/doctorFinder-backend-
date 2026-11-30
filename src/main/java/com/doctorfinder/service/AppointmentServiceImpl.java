package com.doctorfinder.service;

import com.doctorfinder.model.Appointment;
import com.doctorfinder.model.Role;
import com.doctorfinder.repository.AppointmentRepository;
import com.doctorfinder.repository.DoctorRepository;
import com.doctorfinder.repository.UserRepository;
import com.doctorfinder.repository.enumeration.AppointmentStatus;
import com.doctorfinder.responses.AppointmentResponse;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;

    public AppointmentServiceImpl(AppointmentRepository appointmentRepository, UserRepository userRepository, DoctorRepository doctorRepository) {
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
    }

    @Override
    public List<Appointment> findByDoctorId(Long doctorId) {
        return List.of();
    }

    @Override
    public List<Appointment> getAppointmentsByPatientId(Long patientId) {
        return List.of();
    }

    @Override
    public List<Appointment> getAppointmentsByDoctorIdAndPatientId(Long doctorId, Long patientId) {
        return List.of();
    }

    @Override
    public List<Appointment> getAppointmentsByDoctorIdAndStartTime(Long doctorId, LocalDateTime startTime) {
        return List.of();
    }

    @Override
    public List<Appointment> getAppointmentsByPatientIdAndStartTime(Long patientId, LocalDateTime startTime) {
        return List.of();
    }

    @Override
    public List<Appointment> getAppointmentsByDoctorIdAndStartTimeBetween(Long doctorId, LocalDateTime startDate, LocalDateTime endDate) {
        return List.of();
    }

    @Override
    public List<Appointment> getAppointmentsByPatientIdAndStartTimeBetween(Long patientId, LocalDateTime startDate, LocalDateTime endDate) {
        return List.of();
    }

    @Override
    public List<Appointment> getAppointmentsByDoctorIdAndPatientIdAndStartTimeBetween(Long doctorId, Long patientId, LocalDateTime startDate, LocalDateTime endDate) {
        return List.of();
    }

    @Override
    public List<Appointment> getAppointmentsByDoctorIdAndStartTimeAfter(Long doctorId, LocalDateTime startTime) {
        return List.of();
    }

    @Override
    public List<Appointment> getAppointmentsByPatientIdAndStartTimeAfter(Long patientId, LocalDateTime startTime) {
        return List.of();
    }

    @Override
    public List<Appointment> getAppointmentsByDoctorIdAndStartTimeBefore(Long doctorId, LocalDateTime startTime) {
        return List.of();
    }

    @Override
    public List<Appointment> getAppointmentsByPatientIdAndStartTimeBefore(Long patientId, LocalDateTime startTime) {
        return List.of();
    }

    @Override
    public List<Appointment> getAppointmentsByDoctorIdAndStartTimeBetweenAndStatus(Long doctorId, LocalDateTime startDate, LocalDateTime endDate, String status) {
        return List.of();
    }

    @Override
    public List<Appointment> getAppointmentsByPatientIdAndStartTimeBetweenAndStatus(Long patientId, LocalDateTime startDate, LocalDateTime endDate, String status) {
        return List.of();
    }

    @Override
    public List<Appointment> getAppointmentsByDoctorIdAndPatientIdAndStartTimeBetweenAndStatus(Long doctorId, Long patientId, LocalDateTime startDate, LocalDateTime endDate, String status) {
        return List.of();
    }

    @Override
    public List<Appointment> getAppointmentsByDoctorIdAndStartTimeBetweenAndStatusNot(Long doctorId, LocalDateTime startDate, LocalDateTime endDate, String status) {
        return List.of();
    }

    @Override
    public List<Appointment> getAppointmentsByPatientIdAndStartTimeBetweenAndStatusNot(Long patientId, LocalDateTime startDate, LocalDateTime endDate, String status) {
        return List.of();
    }

    @Override
    public List<Appointment> getAppointmentsByDoctorIdAndPatientIdAndStartTimeBetweenAndStatusNot(Long doctorId, Long patientId, LocalDateTime startDate, LocalDateTime endDate, String status) {
        return List.of();
    }

    public AppointmentResponse createAppointment(Long doctorId, Long userId, String date, String time, String reason) {
        return appointmentRepository.createAppointment(doctorId, userId, date, time, reason);
    }
    public AppointmentResponse updateAppointment(Long appointmentId, String date, String time, String reason, Long currentUserId, Set<Role> roles) {
        return  appointmentRepository.updateAppointment(appointmentId, date, time, reason, currentUserId, roles);
    }
    public AppointmentResponse cancelAppointment(Long appointmentId, Long patientId) {
        return appointmentRepository.cancelAppointment(appointmentId, patientId);
    }
    public void deleteAppointment(Long appointmentId) {
        appointmentRepository.deleteAppointment(appointmentId);
    }

    public AppointmentResponse updateAppointmentDateTime(Long appointmentId, String date, String time, Long currentUserId) {
        return appointmentRepository.updateAppointmentDateTime(appointmentId, date, time, currentUserId);
    }

    @Override
    public boolean existsById(Long appointmentId) {
        return false;
    }

    public AppointmentResponse updateAppointmentStatus(Long appointmentId, Long doctorId, AppointmentStatus status, String rejectionReason, String newDate, String newTime, Set<Role> roles) {
        return appointmentRepository.updateAppointmentStatus(appointmentId, doctorId, status, rejectionReason, newDate, newTime, roles);
    }

    public List<AppointmentResponse> getPendingAppointmentsForDoctor(Long doctorId) {
        return appointmentRepository.getPendingAppointmentsForDoctor(doctorId);
    }

    public List<AppointmentResponse> getApprovedAppointmentsForDoctor(Long doctorId) {
        return appointmentRepository.getApprovedAppointmentsForDoctor(doctorId);
    }

    public List<AppointmentResponse> getRejectedAppointmentsForDoctor(Long doctorId) {
        return appointmentRepository.getRejectedAppointmentsForDoctor(doctorId);
    }

    public List<AppointmentResponse> getPendingAppointmentsForPatient(Long userId) {
        return appointmentRepository.getPendingAppointmentsForPatient(userId);
    }

    public List<AppointmentResponse> getApprovedAppointmentsForPatient(Long userId) {
        return appointmentRepository.getApprovedAppointmentsForPatient(userId);
    }

    public List<AppointmentResponse> getRejectedAppointmentsForPatient(Long userId) {
        return appointmentRepository.getRejectedAppointmentsForPatient(userId);
    }

    public List<AppointmentResponse> findAllAppointmentsForAdmin() {
        return appointmentRepository.findAllAppointmentsForAdmin();
    }

    @Override
    public Appointment saveAppointment(Appointment appointment) {
        return null;
    }

    @Override
    public Appointment getAppointmentById(Long appointmentId) {
        return null;
    }
    @Override
    public void deleteByDoctorId(Long doctorId) {
        appointmentRepository.deleteByDoctorId(doctorId);
    }
}
