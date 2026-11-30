package com.doctorfinder.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateAppointmentRequest {
    private Long appointmentId;
    private String date;
    private String time;
    private String description;
}

