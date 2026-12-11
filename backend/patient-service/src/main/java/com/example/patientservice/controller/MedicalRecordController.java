package com.example.patientservice.controller;

import com.example.patientservice.dto.MedicalRecordRequest;
import com.example.patientservice.dto.MedicalRecordResponse;
import com.example.patientservice.dto.PageResponse;
import com.example.patientservice.entity.MedicalRecord;
import com.example.patientservice.service.MedicalRecordService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medical-records")
public class MedicalRecordController {

    private final MedicalRecordService service;

    public MedicalRecordController(MedicalRecordService service) {
        this.service = service;
    }

    @GetMapping
    public List<MedicalRecordResponse> getAll(
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Long appointmentId,
            @RequestParam(required = false) String keyword) {
        return service.getAll(patientId, doctorId, appointmentId, keyword).stream()
                .map(MedicalRecordResponse::from)
                .toList();
    }

    @GetMapping("/search")
    public PageResponse<MedicalRecordResponse> search(
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<MedicalRecordResponse> result = service.search(
                        patientId,
                        doctorId,
                        keyword,
                        PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                                Sort.by(Sort.Direction.DESC, "examinedAt")))
                .map(MedicalRecordResponse::from);
        return PageResponse.from(result);
    }

    @GetMapping("/{id}")
    public MedicalRecordResponse getById(@PathVariable Long id) {
        return MedicalRecordResponse.from(service.getById(id));
    }

    @GetMapping("/appointment/{appointmentId}")
    public MedicalRecordResponse getByAppointmentId(@PathVariable Long appointmentId) {
        return MedicalRecordResponse.from(service.getByAppointmentId(appointmentId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MedicalRecordResponse create(@Valid @RequestBody MedicalRecordRequest request) {
        return MedicalRecordResponse.from(service.create(request.patientId(), toEntity(request)));
    }

    @PutMapping("/{id}")
    public MedicalRecordResponse update(
            @PathVariable Long id,
            @Valid @RequestBody MedicalRecordRequest request) {
        return MedicalRecordResponse.from(service.update(id, toEntity(request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    private MedicalRecord toEntity(MedicalRecordRequest request) {
        MedicalRecord record = new MedicalRecord();
        record.setAppointmentId(request.appointmentId());
        record.setDoctorId(request.doctorId());
        record.setSymptoms(request.symptoms().trim());
        record.setDiagnosis(request.diagnosis().trim());
        record.setPrescription(request.prescription() != null ? request.prescription().trim() : null);
        record.setDoctorNotes(request.doctorNotes() != null ? request.doctorNotes().trim() : null);
        record.setConsultationFee(request.consultationFee());
        record.setMedicineFee(request.medicineFee());
        return record;
    }
}
