package com.clinic.exception;

public class PatientNotFoundException extends NotFoundException {

    public PatientNotFoundException(Long id) {
        super("no patient with id " + id);
    }
}