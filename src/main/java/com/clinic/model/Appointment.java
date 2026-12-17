package com.clinic.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
public class Appointment {
    //fields
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    @ManyToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;

    private LocalDateTime startsAt;
    private String reason;

    @Enumerated(EnumType.STRING)
    private AppointmentStatus status;

    //constractors
    protected Appointment(){}
    public Appointment(Doctor doctor, Patient patient, LocalDateTime startsAt, String reason) {
        this.doctor = doctor;
        this.patient = patient;
        this.startsAt = startsAt;
        this.reason = reason;
        this.status = AppointmentStatus.BOOKED;
    }

    //getters
    public Long getId() {
        return id;
    }
    public Doctor getDoctor() {
        return doctor;
    }
    public Patient getPatient() {
        return patient;
    }
    public LocalDateTime getStartsAt() {
        return startsAt;
    }
    public String getReason() {
        return reason;
    }
    public AppointmentStatus getStatus() {
        return status;
    }
    //setters
    public void setDoctor(Doctor doctor) {
        this.doctor = doctor;
    }
    public void setPatient(Patient patient) {
        this.patient = patient;
    }
    public void setStartsAt(LocalDateTime startsAt) {
        this.startsAt = startsAt;
    }
    public void setReason(String reason) {
        this.reason = reason;
    }
    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }
}
