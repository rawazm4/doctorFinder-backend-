package com.doctorfinder.request;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AppointmentRequest {
    private Long doctorId;
    private Long userId;
    private String date;
    private String time;
    private String description;

    // Constructors
    public AppointmentRequest() {}
    public AppointmentRequest(Long doctorId, Long userId, String date, String time, String description) {
        this.doctorId = doctorId;
        this.userId = userId;
        this.date = date;
        this.time = time;
        this.description = description;
    }
}

