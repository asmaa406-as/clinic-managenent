package com.clinic.web;

import com.clinic.service.AppointmentService;
import com.clinic.web.dto.AppointmentDto;
import com.clinic.web.dto.AppointmentRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    // POST /api/appointments -> 201 Created
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentDto createAppointment(@Valid @RequestBody AppointmentRequest request) {
        return appointmentService.createAppointment(request);
    }

    // GET /api/appointments
    @GetMapping
    public List<AppointmentDto> getAllAppointments() {
        return appointmentService.getAllAppointments();
    }

    // GET /api/appointments/{id}
    @GetMapping("/{id}")
    public AppointmentDto getAppointmentById(@PathVariable Long id) {
        return appointmentService.getAppointmentById(id);
    }

    // PUT /api/appointments/{id}
    @PutMapping("/{id}")
    public AppointmentDto updateAppointment(
            @PathVariable Long id,
            @Valid @RequestBody AppointmentRequest request) {
        return appointmentService.updateAppointment(id, request);
    }

    // DELETE /api/appointments/{id} -> 204 No Content
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAppointment(@PathVariable Long id) {
        appointmentService.deleteAppointment(id);
    }

    //PUT /api/appointments/{id}/cancel
    @PutMapping("/{id}/cancel")
    public AppointmentDto cancelAppointment(@PathVariable Long id){
        return appointmentService.cancelAppointment(id);
    }

    //PUT /api/appointments/{id}/done
    @PutMapping("/{id}/done")
    public AppointmentDto doneAppointment(@PathVariable Long id){
        return appointmentService.doneAppointment(id);
    }
}
