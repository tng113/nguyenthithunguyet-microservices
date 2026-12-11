package com.example.patientservice.client;

import com.example.patientservice.dto.AppointmentSummaryResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

// [GIAO TIEP DONG BO - RESTCLIENT] patient-service -> appointment-service (http://localhost:8082)
@Component
public class AppointmentClient {

    private static final Logger log = LoggerFactory.getLogger(AppointmentClient.class);

    private final RestClient restClient;

    public AppointmentClient(@Value("${services.appointment.url}") String url) {
        this.restClient = RestClient.builder()
                .baseUrl(url)
                .build();
    }

    // [GIAO TIEP DONG BO - RESTCLIENT] Goi GET /api/appointments/{id} ben appointment-service
    public AppointmentSummaryResponse getById(Long appointmentId) {
        try {
            AppointmentSummaryResponse appointment = restClient.get()
                    .uri("/api/appointments/{id}", appointmentId)
                    .retrieve()
                    .body(AppointmentSummaryResponse.class);

            if (appointment == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY, "Appointment Service trả về dữ liệu rỗng");
            }
            return appointment;
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Không tìm thấy lịch hẹn #" + appointmentId, exception);
        } catch (ResourceAccessException exception) {
            log.error("Không thể kết nối Appointment Service khi kiểm tra lịch hẹn #{}", appointmentId);
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Không thể kết nối Appointment Service", exception);
        } catch (RestClientException exception) {
            log.error("Lỗi gọi Appointment Service: {}", exception.getMessage());
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Appointment Service trả về phản hồi không hợp lệ", exception);
        }
    }
}
