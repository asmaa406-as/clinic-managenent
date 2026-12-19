package com.clinic.service;

import com.clinic.exception.*;
import com.clinic.model.Appointment;
import com.clinic.model.AppointmentStatus;
import com.clinic.model.Doctor;
import com.clinic.model.Patient;
import com.clinic.repository.AppointmentRepository;
import com.clinic.repository.DoctorRepository;
import com.clinic.repository.PatientRepository;
import com.clinic.web.dto.AppointmentDto;
import com.clinic.web.dto.AppointmentRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService {

    private static final int MAX_APPOINTMENTS_PER_DAY = 8;

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              DoctorRepository doctorRepository,
                              PatientRepository patientRepository) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    // GET /api/appointments
    public List<AppointmentDto> getAllAppointments() {
        return appointmentRepository.findAll()
                .stream()
                .map(AppointmentDto::new)
                .toList();
    }

    // GET /api/appointments/{id}
    public AppointmentDto getAppointmentById(Long id) {
        return new AppointmentDto(findAppointment(id));
    }

    // POST /api/appointments
    public AppointmentDto createAppointment(AppointmentRequest request) {

        Doctor doctor = findDoctor(request.doctorId());
        Patient patient = findPatient(request.patientId());

        checkBookingRules(request.doctorId(), request.patientId(), request.startsAt(), null);

        Appointment appointment = new Appointment(doctor, patient, request.startsAt(), request.reason());
        return new AppointmentDto(appointmentRepository.save(appointment));
    }

    // PUT /api/appointments/{id}
    public AppointmentDto updateAppointment(Long id, AppointmentRequest request) {

        Appointment appointment = findAppointment(id);

        Doctor doctor = findDoctor(request.doctorId());
        Patient patient = findPatient(request.patientId());

        checkBookingRules(request.doctorId(), request.patientId(), request.startsAt(), id);

        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setStartsAt(request.startsAt());
        appointment.setReason(request.reason());

        return new AppointmentDto(appointmentRepository.save(appointment));
    }

    // DELETE /api/appointments/{id}
    public void deleteAppointment(Long id) {
        appointmentRepository.delete(findAppointment(id));
    }

    //PUT /api/appointments/{id}/cancel
    public AppointmentDto cancelAppointment(Long id){
        return changeStatus (id, AppointmentStatus.CANCELLED);
    }
    //PUT /api/appointments/{id}/done
    public AppointmentDto doneAppointment(Long id){
        return changeStatus (id, AppointmentStatus.DONE);
    }

    // GET /api/doctors/{id}/appointments
    public List<AppointmentDto> getAppointmentsByDoctor(Long doctorId) {
        findDoctor(doctorId);
        return appointmentRepository.findByDoctor_Id(doctorId)
                .stream()
                .map(AppointmentDto::new)
                .toList();
    }

    // GET /api/patients/{id}/appointments
    public List<AppointmentDto> getAppointmentsByPatient(Long patientId) {
        findPatient(patientId);
        return appointmentRepository.findByPatient_Id(patientId)
                .stream()
                .map(AppointmentDto::new)
                .toList();
    }

    private void checkBookingRules(Long doctorId, Long patientId, LocalDateTime startsAt, Long ignoredAppointmentId) {
        // في حالة إنشاء حجز جديد: لا يوجد موعد حالي نحتاج إلى استثنائه.
        if (ignoredAppointmentId == null) {
            // التحقق من أن الدكتور غير مشغول في نفس الموعد.
            if (appointmentRepository.existsByDoctor_IdAndStartsAtAndStatusNot(
                    doctorId, startsAt, AppointmentStatus.CANCELLED)) {
                throw new DoctorBusyException(doctorId, startsAt);
            }
            // التحقق من أن المريض ليس لديه حجز آخر في نفس الوقت.
            if (appointmentRepository.existsByPatient_IdAndStartsAtAndStatusNot(
                    patientId, startsAt, AppointmentStatus.CANCELLED)) {
                throw new PatientBusyException(patientId, startsAt);
            }
            // التحقق من أن الدكتور لم يصل إلى الحد الأقصى للمواعيد اليومية.
            if (countForDay(doctorId, startsAt, null) >= MAX_APPOINTMENTS_PER_DAY) {
                throw new DoctorDayFullException(doctorId, startsAt.toLocalDate());
            }

        } else {
            // في حالة تعديل حجز موجود: نستثني الموعد الحالي من فحص التعارضات.
            // التحقق من عدم وجود موعد آخر للدكتور في نفس الوقت.
            if (appointmentRepository.existsByDoctor_IdAndStartsAtAndStatusNotAndIdNot(
                    doctorId, startsAt, AppointmentStatus.CANCELLED, ignoredAppointmentId)) {
                throw new DoctorBusyException(doctorId, startsAt);
            }
            // التحقق من أن المريض ليس لديه حجز آخر في نفس الوقت.
            if (appointmentRepository.existsByPatient_IdAndStartsAtAndStatusNotAndIdNot(
                    patientId, startsAt, AppointmentStatus.CANCELLED, ignoredAppointmentId)) {
                throw new PatientBusyException(patientId, startsAt);
            }
            // التحقق من عدد مواعيد الدكتور اليومية مع استثناء الموعد الذي يتم تعديله
            if (countForDay(doctorId, startsAt, ignoredAppointmentId) >= MAX_APPOINTMENTS_PER_DAY) {
                throw new DoctorDayFullException(doctorId, startsAt.toLocalDate());
            }
        }
    }
    // حساب عدد المواعيد غير الملغاة للدكتور في يوم محدد.
    private long countForDay(Long doctorId, LocalDateTime startsAt, Long ignoredAppointmentId) {

        // استخراج التاريخ فقط من تاريخ ووقت الموعد.
        LocalDate day = startsAt.toLocalDate();

        // تحديد بداية اليوم ونهاية اليوم.
        LocalDateTime from = day.atStartOfDay();
        LocalDateTime to = day.plusDays(1).atStartOfDay();

        // في حالة إنشاء حجز جديد: حساب جميع المواعيد غير الملغاة في هذا اليوم.
        if (ignoredAppointmentId == null) {
            return appointmentRepository.countByDoctor_IdAndStartsAtBetweenAndStatusNot(
                    doctorId, from, to, AppointmentStatus.CANCELLED);
        }

        // في حالة تعديل حجز: حساب المواعيد مع استثناء الموعد الحالي من العدد.
        return appointmentRepository.countByDoctor_IdAndStartsAtBetweenAndStatusNotAndIdNot(
                doctorId, from, to, AppointmentStatus.CANCELLED, ignoredAppointmentId);
    }


    private Appointment findAppointment(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new AppointmentNotFoundException(id));
    }

    private AppointmentDto changeStatus(Long id,AppointmentStatus newStatus){
        Appointment appointment =findAppointment(id);

        if(appointment.getStatus() != AppointmentStatus.BOOKED){
            throw new AppointmentNotBookedException(id);
        }
        appointment.setStatus(newStatus);
        return new AppointmentDto(appointmentRepository.save(appointment));
    }

    private Doctor findDoctor(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new DoctorNotFoundException(id));
    }

    private Patient findPatient(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException(id));
    }
}
