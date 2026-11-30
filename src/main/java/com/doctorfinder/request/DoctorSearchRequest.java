package com.doctorfinder.request;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class DoctorSearchRequest {
    private String practiceName;
    private String specialization;
    private String clinicHours;
    private String city;
    private Integer age;
    private Integer rating;
    private String gender;
    private String name;
}
