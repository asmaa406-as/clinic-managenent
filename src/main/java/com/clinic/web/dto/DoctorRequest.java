package com.clinic.web.dto;
import jakarta.validation.constraints.NotBlank;


public class DoctorRequest{

    @NotBlank(message="Doctor name is required")
    private String name;
    @NotBlank(message="Doctor specialty is required")
    private String specialty;
    private String room;

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getSpecialty() {
        return specialty;
    }
    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public String getRoom() {
        return room;
    }
    public void setRoom(String room) {
        this.room = room;
    }

}