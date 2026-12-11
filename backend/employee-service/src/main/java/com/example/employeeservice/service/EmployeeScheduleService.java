package com.example.employeeservice.service;

import com.example.employeeservice.entity.AppointmentReservation.Status;
import com.example.employeeservice.entity.Employee;
import com.example.employeeservice.entity.EmployeeSchedule;
import com.example.employeeservice.repository.AppointmentReservationRepository;
import com.example.employeeservice.repository.EmployeeScheduleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmployeeScheduleService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeScheduleService.class);

    private final EmployeeScheduleRepository repository;
    private final EmployeeService employeeService;
    private final AppointmentReservationRepository reservationRepository;

    public EmployeeScheduleService(EmployeeScheduleRepository repository,
                                   EmployeeService employeeService,
                                   AppointmentReservationRepository reservationRepository) {
        this.repository = repository;
        this.employeeService = employeeService;
        this.reservationRepository = reservationRepository;
    }

    public List<EmployeeSchedule> getAll(Long doctorId, LocalDate date) {
        if (doctorId == null && date == null) {
            return repository.findAll();
        }
        return repository.searchList(doctorId, date);
    }

    public Page<EmployeeSchedule> search(Long doctorId, LocalDate date, Pageable pageable) {
        return repository.searchPage(doctorId, date, pageable);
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
        return saveSchedule(null, new EmployeeSchedule(), input);
    }

    public EmployeeSchedule update(Long id, EmployeeSchedule input) {
        return saveSchedule(id, getById(id), input);
    }

    public void delete(Long id) {
        EmployeeSchedule schedule = getById(id);
        long reservedCount = reservationRepository.countBySchedule_IdAndStatus(id, Status.RESERVED);
        if (reservedCount > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Không thể xóa ca trực đang có lịch hẹn giữ chỗ");
        }
        repository.delete(schedule);
        log.info("Đã xóa ca trực id={}", id);
    }

    private EmployeeSchedule saveSchedule(Long currentId,
                                          EmployeeSchedule schedule,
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

        Employee employee = employeeService.getById(employeeId);
        if (!"DOCTOR".equalsIgnoreCase(employee.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Chỉ có thể phân ca trực cho bác sĩ");
        }

        boolean overlapped = repository.existsOverlappingShift(
                employeeId, input.getWorkDate(), input.getStartTime(), input.getEndTime(), currentId);
        if (overlapped) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Ca trực bị trùng thời gian với ca trực khác trong ngày");
        }

        schedule.setEmployee(employee);
        schedule.setWorkDate(input.getWorkDate());
        schedule.setStartTime(input.getStartTime());
        schedule.setEndTime(input.getEndTime());
        schedule.setMaxPatients(input.getMaxPatients());
        EmployeeSchedule saved = repository.save(schedule);
        log.info("Lưu ca trực id={}, doctorId={}, date={}", saved.getId(), employeeId, saved.getWorkDate());
        return saved;
    }
}
