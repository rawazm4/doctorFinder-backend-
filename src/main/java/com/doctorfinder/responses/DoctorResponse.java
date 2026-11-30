package com.doctorfinder.responses;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DoctorResponse {
    private Long id;
    private String specialization;
    private String practiceName;
    private String practiceAddress;
    private String city;
    private Integer rating;
    private String clinicHours;
    private String phoneNumber;
    private Double latitude;
    private Double longitude;
    private String banner;
    private Integer age;
    private String gender;
    private UserPublicResponse user;


    // Constructor for JPQL projection with nested user fields
    public DoctorResponse(Long id, String specialization, String practiceName, String practiceAddress, String city,
                          Integer rating, String clinicHours, String phoneNumber, Double latitude, Double longitude,
                          String banner, Integer age, String gender, Long userId, String doctorEmail, String doctorFirstName,
                          String doctorLastName, String profilePicture) {
        this.id = id;
        this.specialization = specialization;
        this.practiceName = practiceName;
        this.practiceAddress = practiceAddress;
        this.city = city;
        this.rating = rating;
        this.clinicHours = clinicHours;
        this.phoneNumber = phoneNumber;
        this.latitude = latitude;
        this.longitude = longitude;
        this.banner = banner;
        this.age = age;
        this.gender = gender;
        this.user = new UserPublicResponse();
        this.user.setId(userId);
        this.user.setEmail(doctorEmail);
        this.user.setFirstName(doctorFirstName);
        this.user.setLastName(doctorLastName);
        this.user.setProfilePicture(profilePicture);
    }

    public DoctorResponse() { }

    @Getter
    @Setter
    public static class UserPublicResponse {
        private Long id;
        private String email;
        private String firstName;
        private String lastName;
        private String profilePicture;
    }
}
