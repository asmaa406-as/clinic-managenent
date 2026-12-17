package com.clinic.repository;

import com.clinic.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient,Long>{

    boolean existsByPhone(String phone); //بتاكد ان مفيش ارقام تليفون تانية زيها عند اضافة مريض
    boolean existsByPhoneAndIdNot(String phone, Long id); //بتاكد اثناء التعديل

}
