package com.example.patientservice.service;

import com.example.patientservice.entity.Patient;
import com.example.patientservice.repository.MedicalRecordRepository;
import com.example.patientservice.repository.PatientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class PatientService {

    private static final Logger log = LoggerFactory.getLogger(PatientService.class);

    private final PatientRepository repository;
    private final MedicalRecordRepository medicalRecordRepository;

    public PatientService(PatientRepository repository,
                          MedicalRecordRepository medicalRecordRepository) {
        this.repository = repository;
        this.medicalRecordRepository = medicalRecordRepository;
    }

    public List<Patient> getAll(String keyword, Boolean active) {
        String normalizedKeyword = normalizeBlank(keyword);
        if (normalizedKeyword == null && active == null) {
            return repository.findAll();
        }
        return repository.searchList(normalizedKeyword, active);
    }

    public Page<Patient> search(String keyword, Boolean active, Pageable pageable) {
        return repository.searchPage(normalizeBlank(keyword), active, pageable);
    }

    public Patient getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy bệnh nhân"));
    }

    public Patient create(Patient input) {
        input.setId(null);
        if (input.getPatientCode() == null || input.getPatientCode().isBlank()) {
            input.setPatientCode(generatePatientCode());
        } else {
            repository.findByPatientCode(input.getPatientCode())
                    .ifPresent(existing -> {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT, "Mã bệnh nhân đã tồn tại");
                    });
        }

        repository.findByPhone(input.getPhone())
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "Số điện thoại bệnh nhân đã được đăng ký");
                });

        Patient saved = repository.save(input);
        log.info("Tạo hồ sơ bệnh nhân id={}, code={}", saved.getId(), saved.getPatientCode());
        return saved;
    }

    public Patient update(Long id, Patient input) {
        Patient patient = getById(id);

        if (input.getPatientCode() != null && !input.getPatientCode().isBlank()) {
            repository.findByPatientCode(input.getPatientCode())
                    .filter(existing -> !existing.getId().equals(id))
                    .ifPresent(existing -> {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT, "Mã bệnh nhân đã tồn tại");
                    });
            patient.setPatientCode(input.getPatientCode());
        }

        repository.findByPhone(input.getPhone())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "Số điện thoại bệnh nhân đã được sử dụng");
                });

        patient.setFullName(input.getFullName());
        patient.setPhone(input.getPhone());
        patient.setEmail(input.getEmail());
        patient.setDateOfBirth(input.getDateOfBirth());
        if (input.getGender() != null) {
            patient.setGender(input.getGender());
        }
        patient.setAddress(input.getAddress());
        patient.setMedicalHistory(input.getMedicalHistory());
        patient.setActive(input.isActive());

        Patient saved = repository.save(patient);
        log.info("Cập nhật bệnh nhân id={}", saved.getId());
        return saved;
    }

    public void delete(Long id) {
        Patient patient = getById(id);
        if (medicalRecordRepository.existsByPatient_Id(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Bệnh nhân đã có hồ sơ khám bệnh, hãy chuyển trạng thái Ngừng hoạt động thay vì xóa");
        }
        repository.delete(patient);
        log.info("Đã xóa bệnh nhân id={}", id);
    }

    private String generatePatientCode() {
        String suffix = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "BN-" + suffix;
    }

    private String normalizeBlank(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
