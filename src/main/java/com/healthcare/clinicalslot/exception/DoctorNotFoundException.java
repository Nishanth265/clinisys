package com.healthcare.clinicalslot.exception;

public class DoctorNotFoundException extends RuntimeException {

    public DoctorNotFoundException(String message){
        super(message);
    }

}
