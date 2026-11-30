package com.doctorfinder.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Entity
public class Service {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private int duration;

    // One-to-Many relationship with Appointment
    @OneToMany(mappedBy = "service")
    private List<Appointment> appointments;
}