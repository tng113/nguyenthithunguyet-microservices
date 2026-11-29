package com.example.appointmentservice.client;

import com.example.appointmentservice.dto.DoctorResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class EmployeeClient {

    private final RestClient restClient;

    public EmployeeClient(@Value("${services.employee.url}") String url) {
        this.restClient = RestClient.builder()
                .baseUrl(url)
                .build();
    }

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
}