package com.doctorfinder.responses;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PatientProfileResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String province;
    private Integer age;
    private String gender;
    private String profilePicture;

    public PatientProfileResponse(Long id, String firstName, String lastName, String email, String phoneNumber,
                                  String province, Integer age, String gender, String profilePicture) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.province = province;
        this.age = age;
        this.gender = gender;
        this.profilePicture = profilePicture;
    }

    public PatientProfileResponse() {
    }
}
