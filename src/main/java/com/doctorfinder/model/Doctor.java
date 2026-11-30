package com.doctorfinder.model;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Table(name = "DOCTORS")
@Entity
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class Doctor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String specialization;

    @Column(nullable = false)
    private String practiceName;

    @Column(nullable = false)
    private Integer age;

    @Column(nullable = false)
    private String practiceAddress;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private Integer rating;

    @ManyToOne
    @JoinColumn(name = "I_USER", referencedColumnName = "id")
    private User user;

    @OneToMany(mappedBy = "doctor", cascade = CascadeType.ALL)
    List<Favorite> favorites;


    @Column(nullable = false)

    private String clinicHours;

    @Column(unique = true, nullable = false)
    private String phoneNumber;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Column(name = "banner")
    private String banner;
}