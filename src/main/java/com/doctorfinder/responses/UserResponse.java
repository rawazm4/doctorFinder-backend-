package com.doctorfinder.responses;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Getter
@Setter
public class UserResponse {
    private Long id;
    private String province;
    private String email;
    private String firstName;
    private String lastName;
    private String gender;
    private Integer age;
    private String phoneNumber;
    private String profilePicture;
    private Set<RoleResponse> roles;
    private Set<DoctorResponse> doctors;

    public UserResponse(String s, Map<String, List<UserResponse>> result) {
    }

    public UserResponse() {

    }

//    private List<AppointmentResponse> appointments;

    @Getter
    @Setter
    public static class RoleResponse {
        private Long id;
        private String name;
    }

    @Getter
    @Setter
    public static class AppointmentResponse {
        private Long id;
        private LocalDateTime appointmentDate;
        private String status;
    }
}