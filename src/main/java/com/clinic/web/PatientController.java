
package com.clinic.web;

import com.clinic.service.PatientService;
import com.clinic.web.dto.PatientDto;
import com.clinic.web.dto.PatientRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    // Creates a new patient and returns HTTP 201 Created.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PatientDto createPatient(@Valid @RequestBody PatientRequest request) {
        return patientService.createPatient(request);
    }

    // Retrieves all patients.
    @GetMapping
    public List<PatientDto> getAllPatients() {
        return patientService.getAllPatients();
    }

    // Retrieves a patient by ID.
    @GetMapping("/{id}")
    public PatientDto getPatientById(@PathVariable Long id) {
        return patientService.getPatientById(id);
    }

    // Updates an existing patient by ID.
    @PutMapping("/{id}")
    public PatientDto updatePatient(
            @PathVariable Long id,
            @Valid @RequestBody PatientRequest request) {
        return patientService.updatePatient(id, request);
    }

    // Deletes a patient by ID and returns HTTP 204 No Content.
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePatient(@PathVariable Long id) {
        patientService.deletePatient(id);
    }
}
