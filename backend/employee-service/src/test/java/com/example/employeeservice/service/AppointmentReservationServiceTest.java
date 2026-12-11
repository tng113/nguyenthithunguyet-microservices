package com.example.employeeservice.service;

import com.example.employeeservice.dto.AppointmentBookedEvent;
import com.example.employeeservice.dto.AppointmentCancelledEvent;
import com.example.employeeservice.entity.AppointmentReservation;
import com.example.employeeservice.entity.Employee;
import com.example.employeeservice.entity.EmployeeSchedule;
import com.example.employeeservice.repository.AppointmentReservationRepository;
import com.example.employeeservice.repository.EmployeeRepository;
import com.example.employeeservice.repository.EmployeeScheduleRepository;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.example.employeeservice.entity.AppointmentReservation.Status.CANCELLED;
import static com.example.employeeservice.entity.AppointmentReservation.Status.REJECTED;
import static com.example.employeeservice.entity.AppointmentReservation.Status.RESERVED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AppointmentReservationServiceTest {

    private AppointmentReservationRepository reservationRepository;
    private EmployeeRepository employeeRepository;
    private EmployeeScheduleRepository scheduleRepository;
    private AppointmentReservationService service;
    private Employee doctor;
    private EmployeeSchedule schedule;
    private AppointmentBookedEvent event;

    @BeforeEach
    void setUp() {
        reservationRepository = mock(AppointmentReservationRepository.class);
        employeeRepository = mock(EmployeeRepository.class);
        scheduleRepository = mock(EmployeeScheduleRepository.class);
        Validator validator = mock(Validator.class);
        when(validator.validate(any(AppointmentBookedEvent.class))).thenReturn(Set.of());
        service = new AppointmentReservationService(
                reservationRepository, employeeRepository, scheduleRepository, validator);

        doctor = new Employee();
        doctor.setId(7L);
        doctor.setRole("DOCTOR");
        doctor.setActive(true);

        schedule = new EmployeeSchedule();
        schedule.setId(3L);
        schedule.setEmployee(doctor);
        schedule.setWorkDate(LocalDate.of(2026, 6, 1));
        schedule.setStartTime(LocalTime.of(9, 0));
        schedule.setEndTime(LocalTime.of(12, 0));
        schedule.setMaxPatients(1);

        event = new AppointmentBookedEvent(
                42L, 15L, 7L, LocalDateTime.of(2026, 6, 1, 10, 0), "Checkup");
        when(reservationRepository.findByAppointmentId(event.appointmentId()))
                .thenReturn(Optional.empty());
        when(employeeRepository.findById(doctor.getId())).thenReturn(Optional.of(doctor));
        when(scheduleRepository.findByEmployeeAndDateForUpdate(
                doctor.getId(), event.appointmentAt().toLocalDate()))
                .thenReturn(List.of(schedule));
        when(reservationRepository.save(any(AppointmentReservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void reservesAppointmentWhenScheduleHasCapacity() {
        when(reservationRepository.countBySchedule_IdAndStatus(schedule.getId(), RESERVED))
                .thenReturn(0L);

        AppointmentReservation reservation = service.reserve(event);

        assertEquals(RESERVED, reservation.getStatus());
        assertSame(schedule, reservation.getSchedule());
    }

    @Test
    void rejectsAppointmentWhenScheduleIsFull() {
        when(reservationRepository.countBySchedule_IdAndStatus(schedule.getId(), RESERVED))
                .thenReturn(1L);

        AppointmentReservation reservation = service.reserve(event);

        assertEquals(REJECTED, reservation.getStatus());
        assertEquals("Ca trực đã đủ sức chứa", reservation.getRejectionReason());
        verify(reservationRepository).save(reservation);
    }

    @Test
    void duplicateEventReturnsExistingReservationWithoutConsumingCapacity() {
        AppointmentReservation existing = new AppointmentReservation();
        existing.setAppointmentId(event.appointmentId());
        existing.setStatus(RESERVED);
        when(reservationRepository.findByAppointmentId(event.appointmentId()))
                .thenReturn(Optional.of(existing));

        AppointmentReservation result = service.reserve(event);

        assertSame(existing, result);
    }

    @Test
    void cancelReservationReleasesSlotIdempotently() {
        AppointmentReservation existing = new AppointmentReservation();
        existing.setAppointmentId(event.appointmentId());
        existing.setStatus(RESERVED);
        when(reservationRepository.findByAppointmentId(event.appointmentId()))
                .thenReturn(Optional.of(existing));

        service.cancelReservation(new AppointmentCancelledEvent(event.appointmentId(), 7L, "Bệnh nhân bận"));

        assertEquals(CANCELLED, existing.getStatus());
        verify(reservationRepository).save(existing);
    }
}
