package com.svalero.warehouse.exception;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class ErrorResponse {

    private int errorCode;
    private String errorMessage;
    private Map<String, String> errors;

    public ErrorResponse(int errorCode, String errorMessage) {
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.errors = new HashMap<>();
    }
}
