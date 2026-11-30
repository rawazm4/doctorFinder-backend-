package com.doctorfinder.responses;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FavoriteResponse {
    private Long id;
    private Long userId;
    private Long doctorId;
    private String doctorName;
    private String specialty;
    private String practiceName;

    public FavoriteResponse(Long id, Long userId, Long doctorId, String doctorName, String specialty, String practiceName) {
        this.id = id;
        this.userId = userId;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.specialty = specialty;
        this.practiceName = practiceName;
    }
}
