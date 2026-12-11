package com.example.appointmentservice.service;

import com.example.appointmentservice.client.EmployeeClient;
import com.example.appointmentservice.dto.AppointmentBookedEvent;
import com.example.appointmentservice.dto.DoctorResponse;
import com.example.appointmentservice.entity.Appointment;
import com.example.appointmentservice.messaging.AppointmentEventProducer;
import com.example.appointmentservice.repository.AppointmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class AppointmentService {

    private static final Logger log = LoggerFactory.getLogger(AppointmentService.class);

    private final AppointmentRepository repository;
    private final EmployeeClient employeeClient;
    private final AppointmentEventProducer eventProducer;

    public AppointmentService(AppointmentRepository repository,
                              EmployeeClient employeeClient,
                              AppointmentEventProducer eventProducer) {
        this.repository = repository;
        this.employeeClient = employeeClient;
        this.eventProducer = eventProducer;
    }

    public DoctorResponse getDoctor(Long doctorId) {
        return employeeClient.getById(doctorId);
    }

    public List<Appointment> getAll(Appointment.Status status, Long doctorId, Long patientId, LocalDate date, String keyword) {
        String normalizedKeyword = normalizeBlank(keyword);
        if (status == null && doctorId == null && patientId == null && date == null && normalizedKeyword == null) {
            return repository.findAll();
        }
        LocalDateTime startOfDay = date != null ? date.atStartOfDay() : null;
        LocalDateTime endOfDay = date != null ? date.plusDays(1).atStartOfDay() : null;
        return repository.searchList(status, doctorId, patientId, startOfDay, endOfDay, normalizedKeyword);
    }

    public Page<Appointment> search(Appointment.Status status, Long doctorId, Long patientId, LocalDate date, String keyword, Pageable pageable) {
        LocalDateTime startOfDay = date != null ? date.atStartOfDay() : null;
        LocalDateTime endOfDay = date != null ? date.plusDays(1).atStartOfDay() : null;
        return repository.searchPage(status, doctorId, patientId, startOfDay, endOfDay, normalizeBlank(keyword), pageable);
    }

    public Appointment getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy lịch hẹn"));
    }

    public Appointment create(Appointment input) {
        if (repository.existsByPatientIdAndDoctorIdAndAppointmentAtAndStatusNot(
                input.getPatientId(), input.getDoctorId(), input.getAppointmentAt(), Appointment.Status.CANCELLED)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Bệnh nhân đã có lịch hẹn trùng giờ với bác sĩ này");
        }

        DoctorResponse doctor = getDoctor(input.getDoctorId());
        if (!"DOCTOR".equals(doctor.role()) || !doctor.active()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Nhân viên được chọn phải là bác sĩ đang hoạt động");
        }

        var appointmentAt = input.getAppointmentAt();
        var time = appointmentAt.toLocalTime();
        var schedules = employeeClient.getDoctorSchedules(
                doctor.id(), appointmentAt.toLocalDate());

        boolean withinSchedule = Arrays.stream(schedules)
                .anyMatch(schedule -> !time.isBefore(schedule.startTime())
                        && time.isBefore(schedule.endTime()));

        if (!withinSchedule) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Giờ khám nằm ngoài ca trực của bác sĩ");
        }

        input.setStatus(Appointment.Status.PENDING);
        Appointment appointment = saveAppointment(new Appointment(), input);
        log.info("Tạo lịch hẹn mới id={}, patientId={}, doctorId={}, at={}",
                appointment.getId(), appointment.getPatientId(), appointment.getDoctorId(), appointment.getAppointmentAt());

        eventProducer.publish(new AppointmentBookedEvent(
                appointment.getId(),
                appointment.getPatientId(),
                appointment.getDoctorId(),
                appointment.getAppointmentAt(),
                appointment.getReason()));
        return appointment;
    }

    public Appointment update(Long id, Appointment input) {
        Appointment existing = getById(id);
        if (existing.getStatus() == Appointment.Status.COMPLETED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Lịch hẹn đã hoàn tất khám, không được phép chỉnh sửa");
        }
        validateStatusTransition(existing.getStatus(), input.getStatus());
        Appointment saved = saveAppointment(existing, input);
        log.info("Cập nhật lịch hẹn id={}, status={}", saved.getId(), saved.getStatus());
        return saved;
    }

    public Appointment updateStatus(Long id, Appointment.Status newStatus, String notes) {
        Appointment existing = getById(id);
        validateStatusTransition(existing.getStatus(), newStatus);
        existing.setStatus(newStatus);
        if (notes != null && !notes.isBlank()) {
            existing.setNotes(notes.trim());
        }
        Appointment saved = repository.save(existing);
        log.info("Cập nhật trạng thái lịch hẹn id={} -> {}", saved.getId(), saved.getStatus());
        return saved;
    }

    public void delete(Long id) {
        Appointment existing = getById(id);
        if (existing.getStatus() == Appointment.Status.COMPLETED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Lịch hẹn đã hoàn tất khám, không được phép xóa");
        }
        repository.delete(existing);
        log.info("Đã xóa lịch hẹn id={}", id);
    }

    private void validateStatusTransition(Appointment.Status current, Appointment.Status next) {
        if (next == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Trạng thái lịch hẹn không được để null");
        }
        if (current == next) {
            return;
        }
        if (current == Appointment.Status.COMPLETED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Lịch hẹn đã hoàn tất, không thể chuyển trạng thái khác");
        }
        if (current == Appointment.Status.CANCELLED && next != Appointment.Status.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Lịch hẹn đã hủy, không thể khôi phục");
        }
    }

    private Appointment saveAppointment(Appointment appointment, Appointment input) {
        if (input.getStatus() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Trạng thái lịch hẹn không được để null");
        }

        appointment.setPatientId(input.getPatientId());
        appointment.setDoctorId(input.getDoctorId());
        appointment.setAppointmentAt(input.getAppointmentAt());
        appointment.setReason(input.getReason());
        if (input.getNotes() != null) {
            appointment.setNotes(input.getNotes());
        }
        appointment.setStatus(input.getStatus());
        return repository.save(appointment);
    }

    private String normalizeBlank(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
