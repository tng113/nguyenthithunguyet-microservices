package com.example.appointmentservice.service;

import com.example.appointmentservice.client.EmployeeClient;
import com.example.appointmentservice.dto.AppointmentBookedEvent;
import com.example.appointmentservice.dto.DoctorResponse;
import com.example.appointmentservice.entity.Appointment;
import com.example.appointmentservice.messaging.AppointmentEventProducer;
import com.example.appointmentservice.repository.AppointmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;

@Service
public class AppointmentService {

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

    public List<Appointment> getAll() {
        return repository.findAll();
    }

    public Appointment getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy lịch hẹn"));
    }

    public Appointment create(Appointment input) {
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
        eventProducer.publish(new AppointmentBookedEvent(
                appointment.getId(),
                appointment.getPatientId(),
                appointment.getDoctorId(),
                appointment.getAppointmentAt(),
                appointment.getReason()));
        return appointment;
    }

    public Appointment update(Long id, Appointment input) {
        return saveAppointment(getById(id), input);
    }

    public void delete(Long id) {
        repository.delete(getById(id));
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
        appointment.setStatus(input.getStatus());
        return repository.save(appointment);
    }
}