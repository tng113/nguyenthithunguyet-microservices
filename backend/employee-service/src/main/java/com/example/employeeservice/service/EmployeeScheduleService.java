package com.example.employeeservice.service;

import com.example.employeeservice.entity.EmployeeSchedule;
import com.example.employeeservice.repository.EmployeeScheduleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmployeeScheduleService {

    private final EmployeeScheduleRepository repository;
    private final EmployeeService employeeService;

    public EmployeeScheduleService(EmployeeScheduleRepository repository,
                                   EmployeeService employeeService) {
        this.repository = repository;
        this.employeeService = employeeService;
    }

    public List<EmployeeSchedule> getAll() {
        return repository.findAll();
    }

    public List<EmployeeSchedule> findByDoctorAndDate(Long doctorId, LocalDate workDate) {
        return repository.findByEmployee_IdAndWorkDate(doctorId, workDate);
    }

    public EmployeeSchedule getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy ca trực"));
    }

    public EmployeeSchedule create(EmployeeSchedule input) {
        return saveSchedule(new EmployeeSchedule(), input);
    }

    public EmployeeSchedule update(Long id, EmployeeSchedule input) {
        return saveSchedule(getById(id), input);
    }

    public void delete(Long id) {
        repository.delete(getById(id));
    }

    private EmployeeSchedule saveSchedule(EmployeeSchedule schedule,
                                          EmployeeSchedule input) {
        Long employeeId = input.getEmployee().getId();
        if (employeeId == null || employeeId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Cần cung cấp ID nhân viên hợp lệ");
        }

        if (!input.getEndTime().isAfter(input.getStartTime())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Giờ kết thúc phải sau giờ bắt đầu");
        }

        schedule.setEmployee(employeeService.getById(employeeId));
        schedule.setWorkDate(input.getWorkDate());
        schedule.setStartTime(input.getStartTime());
        schedule.setEndTime(input.getEndTime());
        schedule.setMaxPatients(input.getMaxPatients());
        return repository.save(schedule);
    }
}