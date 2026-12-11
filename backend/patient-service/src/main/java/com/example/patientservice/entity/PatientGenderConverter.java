package com.example.patientservice.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Locale;

@Converter
public class PatientGenderConverter implements AttributeConverter<Patient.Gender, String> {

    @Override
    public String convertToDatabaseColumn(Patient.Gender gender) {
        return gender == null ? null : gender.name();
    }

    @Override
    public Patient.Gender convertToEntityAttribute(String value) {
        if (value == null) {
            return null;
        }

        return switch (value.trim().toUpperCase(Locale.ROOT)) {
            case "MALE", "NAM" -> Patient.Gender.MALE;
            case "FEMALE", "NU", "NỮ" -> Patient.Gender.FEMALE;
            case "OTHER", "KHAC", "KHÁC" -> Patient.Gender.OTHER;
            default -> throw new IllegalArgumentException("Unrecognized patient gender value");
        };
    }
}
