package com.clinic.service;
import com.clinic.repository.DoctorRepository;
import com.clinic.repository.AppointmentRepository;
import org.springframework.stereotype.Service;
import com.clinic.model.Doctor;
import com.clinic.web.dto.DoctorDto;
import com.clinic.web.dto.DoctorRequest;
import com.clinic.exception.DoctorNotFoundException;
import com.clinic.exception.DoctorHasAppointmentsException;  
import java.util.List;
import com.clinic.web.dto.AppointmentDto;

@Service
public class DoctorService {
    
    private DoctorRepository doctorRepository;
    private AppointmentRepository appointmentRepository;
    private AppointmentService appointmentService;

    public DoctorService(DoctorRepository doctorRepository, AppointmentRepository appointmentRepository, AppointmentService appointmentService) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.appointmentService = appointmentService;
    }
//Get/api/doctors
    public List<DoctorDto> getAllDoctors(){
       List<Doctor> doctors = doctorRepository.findAll();
       return doctors.stream()
       .map(DoctorDto::new)//.map(doctor -> new DoctorDto(doctor))
       .toList();
    }
//Get/api/doctors/{id}
    public DoctorDto getDoctorById(Long id){
        Doctor doctor = doctorRepository.findById(id)
        .orElseThrow(()-> new DoctorNotFoundException(id));
        return new DoctorDto(doctor);
    } 
//Post/api/doctors
    public DoctorDto createDoctor(DoctorRequest request){
       Doctor doctor = new Doctor(request.getName(),request.getSpecialty(),request.getRoom());
       Doctor savedDoctor = doctorRepository.save(doctor);//return entity 
       return new DoctorDto(savedDoctor);
    } 
//put/api/doctors/{id}
    public DoctorDto updateDoctor(Long id,DoctorRequest request){
        Doctor doctor = doctorRepository.findById(id)
        .orElseThrow(()-> new DoctorNotFoundException(id));
        doctor.setName(request.getName());
        doctor.setSpecialty(request.getSpecialty());
        doctor.setRoom(request.getRoom());
        Doctor updatedDoctor = doctorRepository.save(doctor);
       return new DoctorDto(updatedDoctor);
    } 
//Delete/api/doctors/{id}
    public void deleteDoctor(Long id){
        Doctor doctor = doctorRepository.findById(id)
        .orElseThrow(()-> new DoctorNotFoundException(id));
        if(appointmentRepository.existsByDoctor_Id(id))
            throw new DoctorHasAppointmentsException(id);
        doctorRepository.delete(doctor);
    } 
//Get/api/doctors/{id}/appointments
    public List<AppointmentDto> getAppointmentsByDoctor(Long doctorId) {
    return appointmentService.getAppointmentsByDoctor(doctorId);
    }

}
    