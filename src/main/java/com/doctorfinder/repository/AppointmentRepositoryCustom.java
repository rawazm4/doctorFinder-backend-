package com.doctorfinder.repository;

import com.doctorfinder.model.Appointment;
import com.doctorfinder.model.Role;
import com.doctorfinder.repository.enumeration.AppointmentStatus;
import com.doctorfinder.responses.AppointmentResponse;

import java.util.List;
import java.util.Set;

public interface AppointmentRepositoryCustom {

    AppointmentResponse createAppointment(Long doctorId, Long userId, String date, String time, String reason);

    AppointmentResponse updateAppointment(Long appointmentId, String date, String time, String reason, Long currentUserId, Set<Role> roles);

    AppointmentResponse cancelAppointment(Long appointmentId, Long patientId);

    void deleteAppointment(Long appointmentId);

    AppointmentResponse updateAppointmentStatus(Long appointmentId, Long doctorId, AppointmentStatus status, String rejectionReason, String newDate, String newTime, Set<Role> roles);

    List<AppointmentResponse> getPendingAppointmentsForDoctor(Long doctorId);

    List<AppointmentResponse> getApprovedAppointmentsForDoctor(Long doctorId);

    List<AppointmentResponse> getRejectedAppointmentsForDoctor(Long doctorId);

    List<AppointmentResponse> getPendingAppointmentsForPatient(Long userId);

    List<AppointmentResponse> getApprovedAppointmentsForPatient(Long userId);

    List<AppointmentResponse> getRejectedAppointmentsForPatient(Long userId);

//    AppointmentResponse rejectAppointment(Long appointmentId, String rejectionReason);

    AppointmentResponse updateAppointmentDateTime(Long appointmentId, String date, String time, Long currentUserId);

    List<AppointmentResponse> findAllAppointmentsForDoctor(Long doctorId);

    List<AppointmentResponse> findAllAppointmentsForUser(Long userId);

    List<AppointmentResponse> findAllAppointmentsForAdmin();

    boolean isUserAppointmentOwner(Long appointmentId, Long userId);

    boolean isDoctorAppointmentOwner(Long appointmentId, Long doctorId);




}
