package com.example.patientservice.controller;

import com.example.patientservice.dto.PageResponse;
import com.example.patientservice.dto.PatientRequest;
import com.example.patientservice.dto.PatientResponse;
import com.example.patientservice.entity.Patient;
import com.example.patientservice.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService service;

    public PatientController(PatientService service) {
        this.service = service;
    }

    @GetMapping
    public List<PatientResponse> getAll(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean active) {
        return service.getAll(keyword, active).stream()
                .map(PatientResponse::from)
                .toList();
    }

    @GetMapping("/search")
    public PageResponse<PatientResponse> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<PatientResponse> result = service.search(
                        keyword,
                        active,
                        PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                                Sort.by(Sort.Direction.DESC, "id")))
                .map(PatientResponse::from);
        return PageResponse.from(result);
    }

    @GetMapping("/{id}")
    public PatientResponse getById(@PathVariable Long id) {
        return PatientResponse.from(service.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PatientResponse create(@Valid @RequestBody PatientRequest request) {
        return PatientResponse.from(service.create(toPatient(request)));
    }

    @PutMapping("/{id}")
    public PatientResponse update(
            @PathVariable Long id,
            @Valid @RequestBody PatientRequest request) {
        return PatientResponse.from(service.update(id, toPatient(request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    private Patient toPatient(PatientRequest request) {
        Patient patient = new Patient();
        patient.setPatientCode(trimOrNull(request.patientCode()));
        patient.setFullName(request.fullName().trim());
        patient.setPhone(request.phone().trim());
        patient.setEmail(trimOrNull(request.email()));
        patient.setDateOfBirth(request.dateOfBirth());
        patient.setGender(request.gender() != null ? request.gender() : Patient.Gender.OTHER);
        patient.setAddress(trimOrNull(request.address()));
        patient.setMedicalHistory(trimOrNull(request.medicalHistory()));
        patient.setActive(request.active() == null || request.active());
        return patient;
    }

    private String trimOrNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
