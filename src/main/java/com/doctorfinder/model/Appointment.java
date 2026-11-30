package com.doctorfinder.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "appointments")
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The appointment's start and end times
    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    // Patient's description of their symptoms or reason for the appointment
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    // Diagnosis provided by the doctor (optional until later)
    @Column(columnDefinition = "TEXT")
    private String diagnosis;

    // Appointment status: e.g., "PENDING", "APPROVED", "REJECTED"
    @Column(nullable = false)
    private String status;

    @Column(columnDefinition = "TEXT")
    private String rejectionReason;

    @Column
    private LocalDateTime confirmationTime;

    @ManyToOne
    @JoinColumn(name = "I_USER", nullable = false)
    private User patient;

    @ManyToOne
    @JoinColumn(name = "I_DOCTOR", nullable = false)
    private Doctor doctor;

    // (Optional) A service type if you have one
    @ManyToOne
    @JoinColumn(name = "service_id")
    private Service service;
}