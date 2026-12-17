package com.clinic.exception;

public class AppointmentNotFoundException extends NotFoundException {

    public AppointmentNotFoundException(Long id) {
        super("no appointment with id " + id);
    }
}