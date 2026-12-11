package com.example.appointmentservice.service;

import com.example.appointmentservice.client.EmployeeClient;
import com.example.appointmentservice.client.PatientClient;
import com.example.appointmentservice.dto.AppointmentBookedEvent;
import com.example.appointmentservice.dto.AppointmentCancelledEvent;
import com.example.appointmentservice.dto.ClinicNotificationEvent;
import com.example.appointmentservice.dto.DoctorResponse;
import com.example.appointmentservice.dto.DoctorScheduleResponse;
import com.example.appointmentservice.dto.PatientResponse;
import com.example.appointmentservice.entity.Appointment;
import com.example.appointmentservice.messaging.AppointmentEventProducer;
import com.example.appointmentservice.repository.AppointmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AppointmentServiceTest {

    private AppointmentRepository repository;
    private EmployeeClient employeeClient;
    private PatientClient patientClient;
    private AppointmentEventProducer eventProducer;
    private AppointmentService service;

    @BeforeEach
    void setUp() {
        repository = mock(AppointmentRepository.class);
        employeeClient = mock(EmployeeClient.class);
        patientClient = mock(PatientClient.class);
        eventProducer = mock(AppointmentEventProducer.class);
        service = new AppointmentService(repository, employeeClient, patientClient, eventProducer);
    }

    @Test
    void createAppointmentChecksPatientDoctorScheduleAndPublishesEvents() {
        LocalDateTime appointmentAt = LocalDateTime.of(2026, 12, 20, 9, 30);
        when(repository.existsByPatientIdAndDoctorIdAndAppointmentAtAndStatusNot(
                1L, 2L, appointmentAt, Appointment.Status.CANCELLED)).thenReturn(false);
        when(patientClient.getById(1L)).thenReturn(
                new PatientResponse(1L, "BN-0001", "Nguyễn Văn An", "0912345601", "an@gmail.com", true));
        when(employeeClient.getById(2L)).thenReturn(
                new DoctorResponse(2L, "BS. Minh Khôi", "DOCTOR", "Nội tổng quát", true));
        when(employeeClient.getDoctorSchedules(2L, LocalDate.of(2026, 12, 20))).thenReturn(
                new DoctorScheduleResponse[]{
                        new DoctorScheduleResponse(LocalTime.of(8, 0), LocalTime.of(11, 30))
                });
        when(repository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));

        Appointment input = new Appointment();
        input.setPatientId(1L);
        input.setDoctorId(2L);
        input.setAppointmentAt(appointmentAt);
        input.setReason("Khám định kỳ");

        Appointment saved = service.create(input);

        assertEquals(Appointment.Status.PENDING, saved.getStatus());
        verify(eventProducer).publish(any(AppointmentBookedEvent.class));
        verify(eventProducer).publishNotification(eq("booked"), any(ClinicNotificationEvent.class));
    }

    @Test
    void createAppointmentThrowsWhenPatientServiceUnavailable() {
        LocalDateTime appointmentAt = LocalDateTime.of(2026, 12, 20, 9, 30);
        when(repository.existsByPatientIdAndDoctorIdAndAppointmentAtAndStatusNot(any(), any(), any(), any()))
                .thenReturn(false);
        when(patientClient.getById(1L)).thenThrow(
                new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Không thể kết nối Patient Service"));

        Appointment input = new Appointment();
        input.setPatientId(1L);
        input.setDoctorId(2L);
        input.setAppointmentAt(appointmentAt);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.create(input));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatusCode());
        verify(eventProducer, never()).publish(any());
    }

    @Test
    void cancelAppointmentPublishesCancellationEvent() {
        Appointment existing = new Appointment();
        existing.setPatientId(1L);
        existing.setDoctorId(2L);
        existing.setAppointmentAt(LocalDateTime.now().plusDays(1));
        existing.setStatus(Appointment.Status.CONFIRMED);
        when(repository.findById(5L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));

        Appointment updated = service.updateStatus(5L, Appointment.Status.CANCELLED, "Bệnh nhân đổi lịch");

        assertEquals(Appointment.Status.CANCELLED, updated.getStatus());
        verify(eventProducer).publishCancelled(any(AppointmentCancelledEvent.class));
    }

    @Test
    void cannotDeleteCompletedAppointment() {
        Appointment completed = new Appointment();
        completed.setStatus(Appointment.Status.COMPLETED);
        when(repository.findById(8L)).thenReturn(Optional.of(completed));

        assertThrows(ResponseStatusException.class, () -> service.delete(8L));
        verify(repository, never()).delete(any());
    }
}
