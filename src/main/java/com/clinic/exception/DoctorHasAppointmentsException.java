package com.clinic.exception;

public class DoctorHasAppointmentsException extends ConflictException {

    public DoctorHasAppointmentsException(Long id) {
        super("Cannot delete doctor with id " + id +
              " because there are existing appointments");
    }
}