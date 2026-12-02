package com.healthcare.clinicalslot.exception;

public class NotPatientException extends RuntimeException {
    public NotPatientException(String s) {
        super(s);
    }
}
