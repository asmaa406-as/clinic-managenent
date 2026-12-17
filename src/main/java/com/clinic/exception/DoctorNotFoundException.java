package com.clinic.exception;

public class DoctorNotFoundException extends NotFoundException {

    public DoctorNotFoundException(Long id) {
        super("no doctor with id " + id);
    }
}