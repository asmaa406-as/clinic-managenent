package com.clinic.model;

import jakarta.persistence.*;

@Entity
@Table(name = "doctors")
public class Doctor {
    //fields
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String specialty;
    private String room;
    //constractors
    protected Doctor(){}
    public Doctor(String name , String specialty,String room){
        this.name=name;
        this.room=room;
        this.specialty=specialty;
    }
    //getters
    public Long getId(){
        return id;
    }
    public String getName(){
        return name;
    }
    public String getSpecialty(){
        return specialty;
    }
    public String getRoom(){
        return room;
    }
    //setters
    public void setName(String name) {
        this.name = name;
    }
    public void setRoom(String room) {
        this.room = room;
    }
    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }
}
