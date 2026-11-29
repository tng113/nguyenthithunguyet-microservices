package com.example.appointmentservice.service;

import com.example.appointmentservice.client.EmployeeClient;
import com.example.appointmentservice.dto.DoctorResponse;
import com.example.appointmentservice.entity.Appointment;
import com.example.appointmentservice.repository.AppointmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository repository;
    private final EmployeeClient employeeClient;

    public AppointmentService(AppointmentRepository repository,
                              EmployeeClient employeeClient) {
        this.repository = repository;
        this.employeeClient = employeeClient;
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
        return saveAppointment(new Appointment(), input);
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