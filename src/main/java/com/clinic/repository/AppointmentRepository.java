package com.clinic.repository;

import com.clinic.model.Appointment;
import com.clinic.model.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment,Long>{
    boolean existsByDoctor_Id(Long doctorId);
    
    boolean existsByPatient_Id(long patientId);
    
    boolean existsByDoctor_IdAndStartsAtAndStatusNot(
            Long doctorId, LocalDateTime startsAt, AppointmentStatus status);

    boolean existsByPatient_IdAndStartsAtAndStatusNot(
            Long patientId, LocalDateTime startsAt, AppointmentStatus status);

    long countByDoctor_IdAndStartsAtBetweenAndStatusNot(
            Long doctorId, LocalDateTime from, LocalDateTime to, AppointmentStatus status);

    boolean existsByDoctor_IdAndStartsAtAndStatusNotAndIdNot(
            Long doctorId, LocalDateTime startsAt, AppointmentStatus status, Long id);

    boolean existsByPatient_IdAndStartsAtAndStatusNotAndIdNot(
            Long patientId, LocalDateTime startsAt, AppointmentStatus status, Long id);

    long countByDoctor_IdAndStartsAtBetweenAndStatusNotAndIdNot(
            Long doctorId, LocalDateTime from, LocalDateTime to, AppointmentStatus status, Long id);

    List<Appointment> findByDoctor_Id(Long doctorId);

    List<Appointment> findByPatient_Id(Long patientId);
}