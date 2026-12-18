package com.clinic.exception;

public class AppointmentNotBookedException extends ConflictException{
    public AppointmentNotBookedException(Long id) {
        super("appointment "+id+" is not BOOKED");
    }
}
