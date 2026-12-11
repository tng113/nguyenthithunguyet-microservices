package com.example.employeeservice.controller;

import com.example.employeeservice.dto.AppointmentReservationResponse;
import com.example.employeeservice.service.AppointmentReservationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/appointment-reservations")
public class AppointmentReservationController {

    private final AppointmentReservationService reservationService;

    public AppointmentReservationController(AppointmentReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping
    public List<AppointmentReservationResponse> getAll() {
        return reservationService.getAll().stream()
                .map(AppointmentReservationResponse::from)
                .toList();
    }
}
