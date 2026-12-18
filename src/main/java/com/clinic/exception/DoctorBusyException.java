package com.clinic.exception;

import java.time.LocalDateTime;

public class DoctorBusyException extends ConflictException {

    public DoctorBusyException(Long doctorId, LocalDateTime startsAt) {
        super("doctor with id " + doctorId + " already has an appointment at " + startsAt);
    }
}
