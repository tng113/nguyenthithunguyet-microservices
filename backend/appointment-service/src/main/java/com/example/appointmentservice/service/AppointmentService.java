package com.example.appointmentservice.service;

import com.example.appointmentservice.client.EmployeeClient;
import com.example.appointmentservice.client.PatientClient;
import com.example.appointmentservice.dto.AppointmentBookedEvent;
import com.example.appointmentservice.dto.AppointmentCancelledEvent;
import com.example.appointmentservice.dto.ClinicNotificationEvent;
import com.example.appointmentservice.dto.DoctorResponse;
import com.example.appointmentservice.dto.PatientResponse;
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
    private final PatientClient patientClient;
    private final AppointmentEventProducer eventProducer;

    public AppointmentService(AppointmentRepository repository,
                              EmployeeClient employeeClient,
                              PatientClient patientClient,
                              AppointmentEventProducer eventProducer) {
        this.repository = repository;
        this.employeeClient = employeeClient;
        this.patientClient = patientClient;
        this.eventProducer = eventProducer;
    }

    // [GIAO TIEP DONG BO - RESTCLIENT] Goi employee-service lay thong tin bac si
    public DoctorResponse getDoctor(Long doctorId) {
        return employeeClient.getById(doctorId);
    }

    // [GIAO TIEP DONG BO - RESTCLIENT] Goi patient-service lay thong tin benh nhan
    public PatientResponse getPatient(Long patientId) {
        return patientClient.getById(patientId);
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

        PatientResponse patient = getPatient(input.getPatientId());
        if (!patient.active()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Hồ sơ bệnh nhân đang ngừng hoạt động");
        }

        DoctorResponse doctor = getDoctor(input.getDoctorId());
        if (!"DOCTOR".equals(doctor.role()) || !doctor.active()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Nhân viên được chọn phải là bác sĩ đang hoạt động");
        }

        var appointmentAt = input.getAppointmentAt();
        var time = appointmentAt.toLocalTime();
        // [GIAO TIEP DONG BO - RESTCLIENT] Goi employee-service kiem tra ca truc bac si theo ngay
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

        // [GIAO TIEP BAT DONG BO - RABBITMQ PRODUCER] Phat su kien appointment.created -> employee-service giu cho ca truc
        eventProducer.publish(new AppointmentBookedEvent(
                appointment.getId(),
                appointment.getPatientId(),
                appointment.getDoctorId(),
                appointment.getAppointmentAt(),
                appointment.getReason()));

        // [GIAO TIEP BAT DONG BO - RABBITMQ PRODUCER] Gui thong bao dat lich moi -> clinic.notification.queue
        eventProducer.publishNotification("booked", new ClinicNotificationEvent(
                "APPOINTMENT_BOOKED",
                "Đặt lịch khám mới #" + appointment.getId(),
                "Bệnh nhân " + patient.fullName() + " đặt lịch khám với " + doctor.fullName()
                        + " lúc " + appointment.getAppointmentAt().toString().replace('T', ' '),
                appointment.getId()));

        return appointment;
    }

    public Appointment update(Long id, Appointment input) {
        Appointment existing = getById(id);
        if (existing.getStatus() == Appointment.Status.COMPLETED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Lịch hẹn đã hoàn tất khám, không được phép chỉnh sửa");
        }
        Appointment.Status previousStatus = existing.getStatus();
        validateStatusTransition(previousStatus, input.getStatus());
        Appointment saved = saveAppointment(existing, input);
        log.info("Cập nhật lịch hẹn id={}, status={}", saved.getId(), saved.getStatus());

        if (previousStatus != Appointment.Status.CANCELLED && saved.getStatus() == Appointment.Status.CANCELLED) {
            publishCancellation(saved);
        }
        return saved;
    }

    public Appointment updateStatus(Long id, Appointment.Status newStatus, String notes) {
        Appointment existing = getById(id);
        Appointment.Status previousStatus = existing.getStatus();
        validateStatusTransition(previousStatus, newStatus);
        existing.setStatus(newStatus);
        if (notes != null && !notes.isBlank()) {
            existing.setNotes(notes.trim());
        }
        Appointment saved = repository.save(existing);
        log.info("Cập nhật trạng thái lịch hẹn id={} -> {}", saved.getId(), saved.getStatus());

        if (previousStatus != Appointment.Status.CANCELLED && saved.getStatus() == Appointment.Status.CANCELLED) {
            publishCancellation(saved);
        }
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

    private void publishCancellation(Appointment appointment) {
        // [GIAO TIEP BAT DONG BO - RABBITMQ PRODUCER] Phat su kien appointment.cancelled -> employee-service giai phong cho
        eventProducer.publishCancelled(new AppointmentCancelledEvent(
                appointment.getId(),
                appointment.getDoctorId(),
                appointment.getNotes() != null ? appointment.getNotes() : "Lịch hẹn đã bị hủy"));
        // [GIAO TIEP BAT DONG BO - RABBITMQ PRODUCER] Gui thong bao huy lich -> clinic.notification.queue
        eventProducer.publishNotification("cancelled", new ClinicNotificationEvent(
                "APPOINTMENT_CANCELLED",
                "Hủy lịch hẹn #" + appointment.getId(),
                "Lịch hẹn #" + appointment.getId() + " đã được hủy và hoàn trả chỗ ca trực.",
                appointment.getId()));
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
