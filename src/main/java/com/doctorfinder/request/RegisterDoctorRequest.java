package com.doctorfinder.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterDoctorRequest {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String phoneNumber;
    private String address;
    private String specialization;
    private String practiceName;
    private String practiceAddress;
    private String city;
    private Integer rating;
//    private String licenseNumber;
    private String clinicHours;
    private Integer age;
    private String gender;
    private String province;
    private Double latitude;
    private Double longitude;
    private String profilePicture;
    private String banner;
}