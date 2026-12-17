
package com.clinic.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record PatientRequest(

        @NotBlank(message = "Patient name is required")
        String name,

        @NotBlank(message = "Phone is required")
        @Pattern(regexp = "^01\\d{9}$", message = "Phone must be 11 digits starting with 01")
        String phone,

        @NotNull(message = "Birth date is required")
        @Past(message = "Birth date must be in the past")
        LocalDate birthDate

) {}
