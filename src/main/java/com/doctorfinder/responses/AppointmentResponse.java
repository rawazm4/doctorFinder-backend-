package com.doctorfinder.responses;

import com.doctorfinder.repository.enumeration.AppointmentStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AppointmentResponse {
    private Long id;
    private String date;
    private String time;
    private String description;
    private AppointmentStatus status; // Enum: PENDING, APPROVED, REJECTED, etc.
    private String confirmationTime;
    private String rejectionReason;
    private String doctorName;
    private String doctorSpecialization;
    private String doctorEmail;
    private String patientName;
    private String patientEmail;
    private String doctorPhoneNumber;
    private String patientPhoneNumber;

    public AppointmentResponse(Long id, String date, String time, String description, AppointmentStatus status, String confirmationTime, String rejectionReason, String doctorName, String doctorSpecialization, String doctorEmail, String patientName, String patientEmail, String doctorPhoneNumber, String patientPhoneNumber) {
        this.id = id;
        this.date = date;
        this.time = time;
        this.description = description;
        this.status = status;
        this.confirmationTime = confirmationTime;
        this.rejectionReason = rejectionReason;
        this.doctorName = doctorName;
        this.doctorSpecialization = doctorSpecialization;
        this.doctorEmail = doctorEmail;
        this.patientName = patientName;
        this.patientEmail = patientEmail;
        this.doctorPhoneNumber = doctorPhoneNumber;
        this.patientPhoneNumber = patientPhoneNumber;
    }

}
