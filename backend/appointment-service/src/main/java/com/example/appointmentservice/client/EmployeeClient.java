package com.example.appointmentservice.client;

import com.example.appointmentservice.dto.DoctorResponse;
import com.example.appointmentservice.dto.DoctorScheduleResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

// [GIAO TIEP DONG BO - RESTCLIENT] appointment-service -> employee-service (http://localhost:8081)
@Component
public class EmployeeClient {

    private final RestClient restClient;

    public EmployeeClient(@Value("${services.employee.url}") String url) {
        this.restClient = RestClient.builder()
                .baseUrl(url)
                .build();
    }

    // [GIAO TIEP DONG BO - RESTCLIENT] Goi GET /api/employees/{id} ben employee-service
    public DoctorResponse getById(Long id) {
        try {
            DoctorResponse doctor = restClient.get()
                    .uri("/api/employees/{id}", id)
                    .retrieve()
                    .body(DoctorResponse.class);

            if (doctor == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY, "Employee Service trả về dữ liệu rỗng");
            }
            return doctor;
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Không tìm thấy nhân viên với ID " + id, exception);
        } catch (ResourceAccessException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Không thể kết nối Employee Service", exception);
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Employee Service trả về phản hồi không hợp lệ", exception);
        }
    }

    // [GIAO TIEP DONG BO - RESTCLIENT] Goi GET /api/employee-schedules/doctor/{id}?date=... ben employee-service
    public DoctorScheduleResponse[] getDoctorSchedules(Long doctorId, LocalDate date) {
        try {
            DoctorScheduleResponse[] schedules = restClient.get()
                    .uri("/api/employee-schedules/doctor/{id}?date={date}", doctorId, date)
                    .retrieve()
                    .body(DoctorScheduleResponse[].class);

            if (schedules == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY, "Employee Service trả về dữ liệu ca trực rỗng");
            }
            return schedules;
        } catch (ResourceAccessException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Không thể kết nối Employee Service", exception);
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Không lấy được ca trực từ Employee Service", exception);
        }
    }
}