package com.doctorfinder.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterUserRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String phoneNumber;
    private String province;
    private String role;
    private String gender;
    private Integer age;
    private String profilePicture;
}