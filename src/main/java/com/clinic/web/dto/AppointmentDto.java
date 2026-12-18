package com.clinic.web.dto;

import com.clinic.model.Appointment;

import java.time.LocalDateTime;

// اللي بيرجع للـ client. مفيش entity بيطلع برّه.
public record AppointmentDto(
        Long id,
        Long doctorId,
        String doctorName,
        Long patientId,
        String patientName,
        LocalDateTime startsAt,
        String reason,
        String status
) {
    public AppointmentDto(Appointment appointment) {
        this(
                appointment.getId(),
                appointment.getDoctor().getId(),
                appointment.getDoctor().getName(),
                appointment.getPatient().getId(),
                appointment.getPatient().getName(),
                appointment.getStartsAt(),
                appointment.getReason(),
                appointment.getStatus().name()
        );
    }
}
