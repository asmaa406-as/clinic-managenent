package com.clinic.web.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record AppointmentRequest(

        @NotNull(message = "Doctor id is required")
        Long doctorId,

        @NotNull(message = "Patient id is required")
        Long patientId,

        @NotNull(message = "Appointment time is required")
        @Future(message = "Appointment time must be in the future")
        LocalDateTime startsAt,

        @Size(max = 255, message = "Reason must be at most 255 characters")
        String reason
) {}
