package com.healthcare.clinicalslot.common;

import java.time.LocalDateTime;
import java.util.Map;

public record ApiErrorResponse(
        String message,
        int status,
        LocalDateTime timeStamp,
        Map<String,String> fieldErrors) {

    public ApiErrorResponse(String message, int status, LocalDateTime timeStamp, Map<String, String> fieldErrors) {
        this.message = message;
        this.status = status;
        this.timeStamp = timeStamp;
        this.fieldErrors = fieldErrors;
    }

}

