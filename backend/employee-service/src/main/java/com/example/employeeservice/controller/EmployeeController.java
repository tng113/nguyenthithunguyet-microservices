package com.example.employeeservice.controller;

import com.example.employeeservice.dto.EmployeeRequest;
import com.example.employeeservice.dto.EmployeeResponse;
import com.example.employeeservice.dto.PageResponse;
import com.example.employeeservice.entity.Employee;
import com.example.employeeservice.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @GetMapping
    public List<EmployeeResponse> getAll(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Boolean active) {
        return service.getAll(keyword, role, active)
                .stream()
                .map(EmployeeResponse::from)
                .toList();
    }

    @GetMapping("/search")
    public PageResponse<EmployeeResponse> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<EmployeeResponse> result = service.search(
                        keyword,
                        role,
                        active,
                        PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by(Sort.Direction.DESC, "id")))
                .map(EmployeeResponse::from);
        return PageResponse.from(result);
    }

    @GetMapping("/{id}")
    public EmployeeResponse getById(@PathVariable Long id) {
        return EmployeeResponse.from(service.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse create(@Valid @RequestBody EmployeeRequest request) {
        return EmployeeResponse.from(service.create(toEmployee(request)));
    }

    @PutMapping("/{id}")
    public EmployeeResponse update(@PathVariable Long id,
                                   @Valid @RequestBody EmployeeRequest request) {
        return EmployeeResponse.from(service.update(id, toEmployee(request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    private Employee toEmployee(EmployeeRequest request) {
        Employee employee = new Employee();
        employee.setFullName(request.fullName().trim());
        employee.setRole(request.role().trim().toUpperCase());
        employee.setSpecialty(request.specialty() != null ? request.specialty().trim() : null);
        employee.setPhone(request.phone() != null && !request.phone().isBlank() ? request.phone().trim() : null);
        employee.setEmail(request.email() != null && !request.email().isBlank() ? request.email().trim() : null);
        employee.setActive(request.active() == null || request.active());
        return employee;
    }
}
