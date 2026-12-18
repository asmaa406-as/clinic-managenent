package com.clinic.web.dto; 
import com.clinic.model.Doctor;

public class DoctorDto {
    
    private Long id;
    private String name;
    private String specialty;
    private String room;

    //get DoctorDto from Doctor entity as object then constructor extract the values from Doctor entity and set them to DoctorDto fields
    public DoctorDto(Doctor doctor) {
        this.id = doctor.getId();
        this.name = doctor.getName();
        this.specialty = doctor.getSpecialty();
        this.room = doctor.getRoom();
    }

    //getters
    public Long getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public String getSpecialty() {
        return specialty;
    }
    
    public String getRoom() {
        return room;
    }
    
}