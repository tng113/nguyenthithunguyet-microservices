package com.example.appointmentservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DoctorScheduleResponse(LocalTime startTime, LocalTime endTime) {}