package com.example.employeeservice.controller;

import com.example.employeeservice.dto.EmployeeScheduleRequest;
import com.example.employeeservice.dto.EmployeeScheduleResponse;
import com.example.employeeservice.dto.PageResponse;
import com.example.employeeservice.entity.Employee;
import com.example.employeeservice.entity.EmployeeSchedule;
import com.example.employeeservice.service.EmployeeScheduleService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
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
    public List<EmployeeScheduleResponse> getAll(
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.getAll(doctorId, date).stream()
                .map(EmployeeScheduleResponse::from)
                .toList();
    }

    @GetMapping("/search")
    public PageResponse<EmployeeScheduleResponse> search(
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<EmployeeScheduleResponse> result = service.search(
                        doctorId,
                        date,
                        PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                                Sort.by(Sort.Direction.DESC, "workDate").and(Sort.by("startTime"))))
                .map(EmployeeScheduleResponse::from);
        return PageResponse.from(result);
    }

    @GetMapping("/doctor/{doctorId}")
    public List<EmployeeScheduleResponse> getDoctorSchedules(
            @PathVariable Long doctorId,
            @RequestParam("date")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.findByDoctorAndDate(doctorId, date).stream()
                .map(EmployeeScheduleResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public EmployeeScheduleResponse getById(@PathVariable Long id) {
        return EmployeeScheduleResponse.from(service.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeScheduleResponse create(
            @Valid @RequestBody EmployeeScheduleRequest request) {
        return EmployeeScheduleResponse.from(service.create(toSchedule(request)));
    }

    @PutMapping("/{id}")
    public EmployeeScheduleResponse update(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeScheduleRequest request) {
        return EmployeeScheduleResponse.from(service.update(id, toSchedule(request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    private EmployeeSchedule toSchedule(EmployeeScheduleRequest request) {
        Employee employee = new Employee();
        employee.setId(request.employee().id());

        EmployeeSchedule schedule = new EmployeeSchedule();
        schedule.setEmployee(employee);
        schedule.setWorkDate(request.workDate());
        schedule.setStartTime(request.startTime());
        schedule.setEndTime(request.endTime());
        schedule.setMaxPatients(request.maxPatients());
        return schedule;
    }
}
