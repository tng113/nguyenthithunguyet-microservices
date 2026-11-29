package com.example.employeeservice.controller;

import com.example.employeeservice.entity.EmployeeSchedule;
import com.example.employeeservice.service.EmployeeScheduleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/employee-schedules")
public class EmployeeScheduleController {

    private final EmployeeScheduleService service;

    public EmployeeScheduleController(EmployeeScheduleService service) {
        this.service = service;
    }

    @GetMapping
    public List<EmployeeSchedule> getAll() {
        return service.getAll();
    }

    @GetMapping("/doctor/{doctorId}")
    public List<EmployeeSchedule> getDoctorSchedules(
            @PathVariable Long doctorId,
            @RequestParam("date")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.findByDoctorAndDate(doctorId, date);
    }

    @GetMapping("/{id}")
    public EmployeeSchedule getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeSchedule create(@Valid @RequestBody EmployeeSchedule schedule) {
        return service.create(schedule);
    }

    @PutMapping("/{id}")
    public EmployeeSchedule update(@PathVariable Long id,
                                   @Valid @RequestBody EmployeeSchedule schedule) {
        return service.update(id, schedule);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}