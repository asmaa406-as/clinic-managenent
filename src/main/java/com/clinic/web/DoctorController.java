package com.clinic.web;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.clinic.service.DoctorService;
import java.util.List;
import com.clinic.web.dto.DoctorDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import com.clinic.web.dto.DoctorRequest;
import com.clinic.web.dto.AppointmentDto;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {
    
    private DoctorService doctorService;
    
    public DoctorController(DoctorService doctorService){
        this.doctorService = doctorService;
    }

//Get/api/doctors
    @GetMapping    
    public List<DoctorDto> getAllDoctors(){
        return doctorService.getAllDoctors();
    }
//Get/api/doctors/{id}
    @GetMapping("/{id}")
    public DoctorDto getDoctorById(@PathVariable Long id){
        return doctorService.getDoctorById(id);
    } 
//Post/api/doctors
    @PostMapping
    public ResponseEntity<DoctorDto> createDoctor(@Valid @RequestBody DoctorRequest request){
        return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(doctorService.createDoctor(request));
    }
//put/api/doctors/{id}
    @PutMapping("/{id}")
    public ResponseEntity<DoctorDto> updateDoctor(
        @PathVariable Long id, 
        @Valid @RequestBody DoctorRequest request){
        return ResponseEntity
        .ok(doctorService.updateDoctor(id, request));
    }
//Delete/api/doctors/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDoctor(@PathVariable Long id){
        doctorService.deleteDoctor(id);
        return ResponseEntity.noContent().build();
    }
//Get/api/doctors/{id}/appointments
    @GetMapping("/{id}/appointments")
    public List<AppointmentDto> getAppointmentsByDoctor(@PathVariable Long id) {
    return doctorService.getAppointmentsByDoctor(id);
    }      
}    