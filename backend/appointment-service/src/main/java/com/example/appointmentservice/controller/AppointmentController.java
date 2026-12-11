package com.example.appointmentservice.controller;

import com.example.appointmentservice.dto.*;
import com.example.appointmentservice.entity.Appointment;
import com.example.appointmentservice.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService service;

    public AppointmentController(AppointmentService service) {
        this.service = service;
    }

    @GetMapping
    public List<AppointmentResponse> getAll(
            @RequestParam(required = false) Appointment.Status status,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String keyword) {
        return service.getAll(status, doctorId, patientId, date, keyword).stream()
                .map(AppointmentResponse::from)
                .toList();
    }

    @GetMapping("/search")
    public PageResponse<AppointmentResponse> search(
            @RequestParam(required = false) Appointment.Status status,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<AppointmentResponse> result = service.search(
                        status, doctorId, patientId, date, keyword,
                        PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                                Sort.by(Sort.Direction.DESC, "appointmentAt")))
                .map(AppointmentResponse::from);
        return PageResponse.from(result);
    }

    @GetMapping("/{id}")
    public AppointmentResponse getById(@PathVariable Long id) {
        return AppointmentResponse.from(service.getById(id));
    }

    @GetMapping("/doctor/{id}")
    public DoctorResponse getDoctor(@PathVariable Long id) {
        return service.getDoctor(id);
    }

    @GetMapping("/patient/{id}")
    public PatientResponse getPatient(@PathVariable Long id) {
        return service.getPatient(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse create(@Valid @RequestBody AppointmentRequest request) {
        Appointment appointment = new Appointment();
        appointment.setPatientId(request.patientId());
        appointment.setDoctorId(request.doctorId());
        appointment.setAppointmentAt(request.appointmentAt());
        appointment.setReason(request.reason() != null ? request.reason().trim() : null);
        appointment.setStatus(Appointment.Status.PENDING);

        return AppointmentResponse.from(service.create(appointment));
    }

    @PutMapping("/{id}")
    public AppointmentResponse update(
            @PathVariable Long id,
            @Valid @RequestBody AppointmentUpdateRequest request) {
        Appointment appointment = new Appointment();
        appointment.setPatientId(request.patientId());
        appointment.setDoctorId(request.doctorId());
        appointment.setAppointmentAt(request.appointmentAt());
        appointment.setReason(request.reason() != null ? request.reason().trim() : null);
        appointment.setStatus(request.status());

        return AppointmentResponse.from(service.update(id, appointment));
    }

    @PatchMapping("/{id}/status")
    public AppointmentResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody AppointmentStatusUpdateRequest request) {
        return AppointmentResponse.from(
                service.updateStatus(id, request.status(), request.notes()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
