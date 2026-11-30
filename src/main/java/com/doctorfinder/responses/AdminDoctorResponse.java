// Java
package com.doctorfinder.responses;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminDoctorResponse {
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
    private UserAdminResponse user;

    // Constructor for JPQL projection with nested user fields
    public AdminDoctorResponse(Long id, String specialization, String practiceName, String practiceAddress, String city,
                               Integer rating, String clinicHours, String phoneNumber, Double latitude, Double longitude,
                               String banner, Integer age, Long doctorId, String doctorEmail, String doctorFirstName,
                               String doctorLastName, String profilePicture, boolean enabled, boolean locked, String roles,
                               String gender, String province) {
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
        this.user = new UserAdminResponse();
        this.user.setId(doctorId);
        this.user.setEmail(doctorEmail);
        this.user.setFirstName(doctorFirstName);
        this.user.setLastName(doctorLastName);
        this.user.setProfilePicture(profilePicture);
        this.user.setEnabled(enabled);
        this.user.setLocked(locked);
        this.user.setRoles(roles);
        this.user.setGender(gender);
        this.user.setProvince(province);
    }

    public AdminDoctorResponse() { }

    @Getter
    @Setter
    public static class UserAdminResponse {
        private Long id;
        private String email;
        private String firstName;
        private String lastName;
        private String profilePicture;
        private boolean enabled;
        private boolean locked;
        private String roles;
        private String gender;
        private String province;
    }
}