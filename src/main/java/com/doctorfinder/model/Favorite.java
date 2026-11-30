package com.doctorfinder.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Favorite {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "I_USER", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "I_DOCTOR", nullable = false)
    private Doctor doctor;

    private LocalDateTime createdAt = LocalDateTime.now();
}