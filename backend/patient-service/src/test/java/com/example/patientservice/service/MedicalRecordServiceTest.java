package com.example.patientservice.service;

import com.example.patientservice.client.AppointmentClient;
import com.example.patientservice.dto.AppointmentSummaryResponse;
import com.example.patientservice.dto.MedicalRecordCreatedEvent;
import com.example.patientservice.entity.MedicalRecord;
import com.example.patientservice.entity.Patient;
import com.example.patientservice.messaging.MedicalRecordEventProducer;
import com.example.patientservice.repository.MedicalRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class MedicalRecordServiceTest {

    private MedicalRecordRepository repository;
    private PatientService patientService;
    private AppointmentClient appointmentClient;
    private MedicalRecordEventProducer eventProducer;
    private MedicalRecordService service;
    private Patient patient;

    @BeforeEach
    void setUp() {
        repository = mock(MedicalRecordRepository.class);
        patientService = mock(PatientService.class);
        appointmentClient = mock(AppointmentClient.class);
        eventProducer = mock(MedicalRecordEventProducer.class);
        service = new MedicalRecordService(repository, patientService, appointmentClient, eventProducer);

        patient = new Patient();
        patient.setId(1L);
        patient.setFullName("Nguyễn Văn An");
        patient.setActive(true);
    }

    @Test
    void createsRecordAndPublishesEventForConfirmedAppointment() {
        when(repository.findByAppointmentId(10L)).thenReturn(Optional.empty());
        when(patientService.getById(1L)).thenReturn(patient);
        when(appointmentClient.getById(10L)).thenReturn(new AppointmentSummaryResponse(
                10L, 1L, 2L, LocalDateTime.now().plusHours(2), "Đau đầu", "CONFIRMED"));
        when(repository.save(any(MedicalRecord.class))).thenAnswer(inv -> {
            MedicalRecord r = inv.getArgument(0);
            r.setId(99L);
            return r;
        });

        MedicalRecord input = new MedicalRecord();
        input.setAppointmentId(10L);
        input.setDoctorId(2L);
        input.setSymptoms("Đau đầu, sốt nhẹ");
        input.setDiagnosis("Cảm cúm thông thường");
        input.setConsultationFee(new BigDecimal("200000"));
        input.setMedicineFee(new BigDecimal("85000"));

        MedicalRecord saved = service.create(1L, input);

        assertEquals(99L, saved.getId());
        verify(eventProducer).publishCreated(any(MedicalRecordCreatedEvent.class));
    }

    @Test
    void rejectsRecordWhenAppointmentIsCancelled() {
        when(repository.findByAppointmentId(10L)).thenReturn(Optional.empty());
        when(patientService.getById(1L)).thenReturn(patient);
        when(appointmentClient.getById(10L)).thenReturn(new AppointmentSummaryResponse(
                10L, 1L, 2L, LocalDateTime.now().plusHours(2), "Đau đầu", "CANCELLED"));

        MedicalRecord input = new MedicalRecord();
        input.setAppointmentId(10L);
        input.setDoctorId(2L);
        input.setSymptoms("Đau đầu");
        input.setDiagnosis("Cảm");

        assertThrows(ResponseStatusException.class, () -> service.create(1L, input));
        verify(eventProducer, never()).publishCreated(any());
    }
}
