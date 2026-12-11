package com.example.employeeservice.service;

import com.example.employeeservice.dto.AppointmentBookedEvent;
import com.example.employeeservice.entity.AppointmentReservation;
import com.example.employeeservice.entity.Employee;
import com.example.employeeservice.entity.EmployeeSchedule;
import com.example.employeeservice.repository.AppointmentReservationRepository;
import com.example.employeeservice.repository.EmployeeRepository;
import com.example.employeeservice.repository.EmployeeScheduleRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

import static com.example.employeeservice.entity.AppointmentReservation.Status.REJECTED;
import static com.example.employeeservice.entity.AppointmentReservation.Status.RESERVED;

@Service
public class AppointmentReservationService {

    private final AppointmentReservationRepository reservationRepository;
    private final EmployeeRepository employeeRepository;
    private final EmployeeScheduleRepository scheduleRepository;
    private final Validator validator;

    public AppointmentReservationService(
            AppointmentReservationRepository reservationRepository,
            EmployeeRepository employeeRepository,
            EmployeeScheduleRepository scheduleRepository,
            Validator validator) {
        this.reservationRepository = reservationRepository;
        this.employeeRepository = employeeRepository;
        this.scheduleRepository = scheduleRepository;
        this.validator = validator;
    }

    @Transactional
    public AppointmentReservation reserve(AppointmentBookedEvent event) {
        Set<ConstraintViolation<AppointmentBookedEvent>> violations = validator.validate(event);
        if (!violations.isEmpty()) {
            String details = violations.stream()
                    .map(violation -> violation.getPropertyPath() + " " + violation.getMessage())
                    .sorted()
                    .reduce((first, second) -> first + "; " + second)
                    .orElse("Invalid appointment event");
            throw new AmqpRejectAndDontRequeueException(
                    "Invalid appointment event: " + details);
        }

        var existing = reservationRepository.findByAppointmentId(event.appointmentId());
        if (existing.isPresent()) {
            return existing.get();
        }

        AppointmentReservation reservation = new AppointmentReservation();
        reservation.setAppointmentId(event.appointmentId());
        reservation.setPatientId(event.patientId());
        reservation.setDoctorId(event.doctorId());
        reservation.setAppointmentAt(event.appointmentAt());
        reservation.setReason(event.reason());

        Employee doctor = employeeRepository.findById(event.doctorId()).orElse(null);
        if (doctor == null || !"DOCTOR".equals(doctor.getRole()) || !doctor.isActive()) {
            return reject(reservation, "Bác sĩ không tồn tại hoặc không hoạt động");
        }

        List<EmployeeSchedule> schedules = scheduleRepository.findByEmployeeAndDateForUpdate(
                doctor.getId(), event.appointmentAt().toLocalDate());
        var appointmentTime = event.appointmentAt().toLocalTime();
        EmployeeSchedule matchingSchedule = schedules.stream()
                .filter(schedule -> !appointmentTime.isBefore(schedule.getStartTime())
                        && appointmentTime.isBefore(schedule.getEndTime()))
                .findFirst()
                .orElse(null);

        if (matchingSchedule == null) {
            return reject(reservation, "Không tìm thấy ca trực phù hợp");
        }

        long reservationCount = reservationRepository.countBySchedule_IdAndStatus(
                matchingSchedule.getId(), RESERVED);
        if (reservationCount >= matchingSchedule.getMaxPatients()) {
            return reject(reservation, "Ca trực đã đủ sức chứa");
        }

        reservation.setSchedule(matchingSchedule);
        reservation.setStatus(RESERVED);
        return reservationRepository.save(reservation);
    }

    public List<AppointmentReservation> getAll() {
        return reservationRepository.findAllByOrderByReceivedAtDesc();
    }

    private AppointmentReservation reject(AppointmentReservation reservation, String reason) {
        reservation.setStatus(REJECTED);
        reservation.setRejectionReason(reason);
        return reservationRepository.save(reservation);
    }
}
