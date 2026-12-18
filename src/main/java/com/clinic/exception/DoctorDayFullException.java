package com.clinic.exception;

import java.time.LocalDate;

public class DoctorDayFullException extends ConflictException {

    public DoctorDayFullException(Long doctorId, LocalDate day) {
        super("doctor with id " + doctorId + " already has 8 appointments on " + day);
    }
}
