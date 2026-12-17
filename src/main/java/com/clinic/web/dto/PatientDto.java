//ده اللي هنرجعه للمستخدم و فيه ال age اللي هنحسبه
package com.clinic.web.dto;

import java.time.LocalDate;

public record PatientDto(
        Long id,
        String name,
        String phone,
        LocalDate birthDate,
        int age
) {}
