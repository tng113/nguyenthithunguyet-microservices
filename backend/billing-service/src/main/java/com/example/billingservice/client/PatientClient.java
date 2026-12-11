package com.example.billingservice.client;

import com.example.billingservice.dto.PatientSummaryResponse;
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

// [GIAO TIEP DONG BO - RESTCLIENT] billing-service -> patient-service (http://localhost:8083)
@Component
public class PatientClient {

    private static final Logger log = LoggerFactory.getLogger(PatientClient.class);

    private final RestClient restClient;

    public PatientClient(@Value("${services.patient.url}") String url) {
        this.restClient = RestClient.builder()
                .baseUrl(url)
                .build();
    }

    // [GIAO TIEP DONG BO - RESTCLIENT] Goi GET /api/patients/{id} ben patient-service
    public PatientSummaryResponse getById(Long patientId) {
        try {
            PatientSummaryResponse patient = restClient.get()
                    .uri("/api/patients/{id}", patientId)
                    .retrieve()
                    .body(PatientSummaryResponse.class);

            if (patient == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY, "Patient Service trả về dữ liệu rỗng");
            }
            return patient;
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Không tìm thấy bệnh nhân #" + patientId, exception);
        } catch (ResourceAccessException exception) {
            log.error("Không thể kết nối Patient Service khi kiểm tra bệnh nhân #{}", patientId);
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Không thể kết nối Patient Service", exception);
        } catch (RestClientException exception) {
            log.error("Lỗi gọi Patient Service: {}", exception.getMessage());
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Patient Service trả về phản hồi không hợp lệ", exception);
        }
    }
}
