package com.doctorfinder.responses;

import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
public class ApiResponse {
    private HttpStatus status = HttpStatus.OK;
    private String message;
    private List<String> errors;
    private Map<String, ?> data = new HashMap<>();

    public ApiResponse() {}

    public ApiResponse(String message, Map<String, ?> data) {
        this.message = message;
        this.data = data;
    }
}