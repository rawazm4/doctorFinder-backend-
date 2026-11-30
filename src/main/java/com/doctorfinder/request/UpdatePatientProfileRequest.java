package com.doctorfinder.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdatePatientProfileRequest {
    private Long patientId;
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String phoneNumber;
    private String province;
    private Integer age;
    private String gender;
    private String profilePicture;
}