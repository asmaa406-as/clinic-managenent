package com.clinic.exception;

import java.time.LocalDateTime;

public class PatientBusyException extends ConflictException {

    public PatientBusyException(Long patientId, LocalDateTime startsAt) {
        super("patient with id " + patientId + " already has an appointment at " + startsAt);
    }
}
