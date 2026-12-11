package com.example.employeeservice.service;

import com.example.employeeservice.entity.Employee;
import com.example.employeeservice.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    public List<Employee> getAll(String keyword, String role, Boolean active) {
        String normalizedKeyword = normalizeBlank(keyword);
        String normalizedRole = normalizeBlank(role);
        if (normalizedKeyword == null && normalizedRole == null && active == null) {
            return repository.findAll();
        }
        return repository.searchList(normalizedKeyword, normalizedRole, active);
    }

    public Page<Employee> search(String keyword, String role, Boolean active, Pageable pageable) {
        return repository.searchPage(
                normalizeBlank(keyword),
                normalizeBlank(role),
                active,
                pageable);
    }

    public Employee getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy nhân viên"));
    }

    public Employee create(Employee employee) {
        employee.setId(null);
        Employee saved = repository.save(employee);
        log.info("Tạo nhân viên mới id={}, role={}", saved.getId(), saved.getRole());
        return saved;
    }

    public Employee update(Long id, Employee input) {
        Employee employee = getById(id);
        employee.setFullName(input.getFullName());
        employee.setRole(input.getRole());
        employee.setSpecialty(input.getSpecialty());
        employee.setPhone(input.getPhone());
        employee.setEmail(input.getEmail());
        employee.setActive(input.isActive());
        Employee saved = repository.save(employee);
        log.info("Cập nhật nhân viên id={}", saved.getId());
        return saved;
    }

    public void delete(Long id) {
        Employee employee = getById(id);
        try {
            repository.delete(employee);
            repository.flush();
            log.info("Đã xóa nhân viên id={}", id);
        } catch (DataIntegrityViolationException exception) {
            log.warn("Không thể xóa nhân viên id={} do còn dữ liệu liên quan", id);
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Nhân viên đang có ca trực", exception);
        }
    }

    private String normalizeBlank(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
