
package com.clinic.service;

import com.clinic.exception.DuplicatePhoneException;
import com.clinic.exception.PatientNotFoundException;
import com.clinic.model.Patient;
import com.clinic.repository.AppointmentRepository;
import com.clinic.repository.PatientRepository;
import com.clinic.web.dto.PatientDto;
import com.clinic.web.dto.PatientRequest;
import com.clinic.repository.AppointmentRepository;
import com.clinic.exception.PatientHasAppointmentsException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;

    public PatientService(
            PatientRepository patientRepository,
            AppointmentRepository appointmentRepository
    ) {
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
    }

    // Creates a new patient after checking that the phone number is not already used.
    public PatientDto createPatient(PatientRequest request) {

        if (patientRepository.existsByPhone(request.phone())) {
            throw new DuplicatePhoneException();
        }

        Patient patient = new Patient(
                request.name(),
                request.phone(),
                request.birthDate()
        );

        Patient savedPatient = patientRepository.save(patient);

        return toDto(savedPatient);
    }

    // Retrieves a patient by ID or throws an exception if the patient does not exist.
    public PatientDto getPatientById(Long id) {

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException(id));

        return toDto(patient);
    }

    // Converts a Patient entity into a PatientDto and calculates the patient's age.
    private PatientDto toDto(Patient patient) {

        int age = Period.between(
                patient.getBirthDate(),
                LocalDate.now()
        ).getYears();

        return new PatientDto(
                patient.getId(),
                patient.getName(),
                patient.getPhone(),
                patient.getBirthDate(),
                age
        );
    }

    // Retrieves all patients and converts them into PatientDto objects.
    public List<PatientDto> getAllPatients() {

        return patientRepository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // Updates an existing patient's information after checking the phone number is not used by another patient.
    public PatientDto updatePatient(Long id, PatientRequest request) {

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException(id));

        if (patientRepository.existsByPhoneAndIdNot(request.phone(), id)) {
            throw new DuplicatePhoneException();
        }

        patient.setName(request.name());
        patient.setPhone(request.phone());
        patient.setBirthDate(request.birthDate());

        Patient updatedPatient = patientRepository.save(patient);

        return toDto(updatedPatient);
    }

    // Deletes a patient only if they have no appointments.
    public void deletePatient(Long id) {

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException(id));

        if (appointmentRepository.existsByPatient_Id(id)) {
            throw new PatientHasAppointmentsException(id);
        }

        patientRepository.delete(patient);
    }
}
