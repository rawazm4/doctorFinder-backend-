package com.doctorfinder.request;

import com.doctorfinder.repository.enumeration.AppointmentStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApproveAppointmentRequest {
    private Long appointmentId;
    private AppointmentStatus status;  // APPROVED, REJECTED
    private String rejectionReason; // Optional
    private String newDate; // Optional
    private String newTime; // Optional
}
