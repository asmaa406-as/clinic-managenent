package com.clinic.repository;

import com.clinic.model.Appointment;
import com.clinic.model.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment,Long>{
    boolean existsByDoctor_Id(Long doctorId);// هل الدكتور ده عنده أي مواعيد؟ (قبل ما نمسحه)
    boolean existsByPatient_Id(Long patientId);// هل المريض ده عنده أي مواعيد؟ (قبل ما نمسحه)
    boolean existsByDoctor_IdAndStartsAtAndStatusNot(
            Long doctorId, LocalDateTime startsAt, AppointmentStatus status);     // هل الدكتور عنده ميعاد في الوقت ده (ومش ملغي)؟
    boolean existsByPatient_IdAndStartsAtAndStatusNot(
            Long patientId, LocalDateTime startsAt, AppointmentStatus status);     // هل المريض عنده ميعاد في الوقت ده (ومش ملغي)؟
    long countByDoctor_IdAndStartsAtBetweenAndStatusNot(
            Long doctorId, LocalDateTime from, LocalDateTime to, AppointmentStatus status);  // كام ميعاد عند الدكتور بين أول اليوم وآخره (من غير الملغي)؟
    boolean existsByDoctor_IdAndStartsAtAndStatusNotAndIdNot(
            Long doctorId, LocalDateTime startsAt, AppointmentStatus status, Long id); // هل الدكتور عنده ميعاد تاني في الوقت ده؟ (غير الميعاد اللي بنعدله)
    boolean existsByPatient_IdAndStartsAtAndStatusNotAndIdNot(
            Long patientId, LocalDateTime startsAt, AppointmentStatus status, Long id);// هل المريض عنده ميعاد تاني في الوقت ده؟ (غير الميعاد اللي بنعدله)
    long countByDoctor_IdAndStartsAtBetweenAndStatusNotAndIdNot(
            Long doctorId, LocalDateTime from, LocalDateTime to, AppointmentStatus status, Long id); // كام ميعاد عند الدكتور في اليوم ده؟ (من غير الملغي، ومن غير الميعاد اللي بنعدله)

    List<Appointment> findByDoctor_Id(Long doctorId);    // كل مواعيد دكتور معين
    List<Appointment> findByPatient_Id(Long patientId);     // كل مواعيد مريض معين
}