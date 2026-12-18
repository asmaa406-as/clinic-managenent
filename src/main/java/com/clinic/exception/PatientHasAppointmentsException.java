
package com.clinic.exception;

public class PatientHasAppointmentsException extends RuntimeException {

    public PatientHasAppointmentsException(Long patientId) {
        super("Cannot delete patient with ID " + patientId + " because they have appointments.");
    }
}
