package com.example.patientservice.service;

import com.example.patientservice.entity.MedicalRecord;
import com.example.patientservice.entity.Patient;
import com.example.patientservice.repository.MedicalRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class MedicalRecordService {

    private static final Logger log = LoggerFactory.getLogger(MedicalRecordService.class);

    private final MedicalRecordRepository repository;
    private final PatientService patientService;

    public MedicalRecordService(MedicalRecordRepository repository,
                                PatientService patientService) {
        this.repository = repository;
        this.patientService = patientService;
    }

    public List<MedicalRecord> getAll(Long patientId, Long doctorId, Long appointmentId, String keyword) {
        String normalizedKeyword = normalizeBlank(keyword);
        if (patientId == null && doctorId == null && appointmentId == null && normalizedKeyword == null) {
            return repository.findAll();
        }
        return repository.searchList(patientId, doctorId, appointmentId, normalizedKeyword);
    }

    public Page<MedicalRecord> search(Long patientId, Long doctorId, String keyword, Pageable pageable) {
        return repository.searchPage(patientId, doctorId, normalizeBlank(keyword), pageable);
    }

    public MedicalRecord getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy hồ sơ khám bệnh"));
    }

    public MedicalRecord getByAppointmentId(Long appointmentId) {
        return repository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Chưa có hồ sơ khám cho lịch hẹn #" + appointmentId));
    }

    public MedicalRecord create(Long patientId, MedicalRecord input) {
        repository.findByAppointmentId(input.getAppointmentId())
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Lịch hẹn #" + input.getAppointmentId() + " đã có hồ sơ khám bệnh");
                });

        Patient patient = patientService.getById(patientId);
        if (!patient.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Hồ sơ bệnh nhân đang ngừng hoạt động");
        }

        input.setId(null);
        input.setPatient(patient);
        normalizeFees(input);
        MedicalRecord saved = repository.save(input);
        log.info("Tạo hồ sơ khám id={}, appointmentId={}, patientId={}",
                saved.getId(), saved.getAppointmentId(), patientId);
        return saved;
    }

    public MedicalRecord update(Long id, MedicalRecord input) {
        MedicalRecord existing = getById(id);
        existing.setSymptoms(input.getSymptoms());
        existing.setDiagnosis(input.getDiagnosis());
        existing.setPrescription(input.getPrescription());
        existing.setDoctorNotes(input.getDoctorNotes());
        if (input.getConsultationFee() != null) {
            existing.setConsultationFee(input.getConsultationFee());
        }
        if (input.getMedicineFee() != null) {
            existing.setMedicineFee(input.getMedicineFee());
        }
        MedicalRecord saved = repository.save(existing);
        log.info("Cập nhật hồ sơ khám id={}", saved.getId());
        return saved;
    }

    public void delete(Long id) {
        MedicalRecord record = getById(id);
        repository.delete(record);
        log.info("Đã xóa hồ sơ khám id={}", id);
    }

    private void normalizeFees(MedicalRecord record) {
        if (record.getConsultationFee() == null) {
            record.setConsultationFee(new BigDecimal("200000.00"));
        }
        if (record.getMedicineFee() == null) {
            record.setMedicineFee(BigDecimal.ZERO);
        }
    }

    private String normalizeBlank(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
