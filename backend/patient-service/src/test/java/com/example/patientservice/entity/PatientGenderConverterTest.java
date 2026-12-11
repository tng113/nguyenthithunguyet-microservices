package com.example.patientservice.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PatientGenderConverterTest {

    private final PatientGenderConverter converter = new PatientGenderConverter();

    @Test
    void readsLegacyVietnameseAndCanonicalGenderValues() {
        assertEquals(Patient.Gender.MALE, converter.convertToEntityAttribute("Nam"));
        assertEquals(Patient.Gender.FEMALE, converter.convertToEntityAttribute("Nu"));
        assertEquals(Patient.Gender.FEMALE, converter.convertToEntityAttribute("Nữ"));
        assertEquals(Patient.Gender.OTHER, converter.convertToEntityAttribute("OTHER"));
    }

    @Test
    void writesCanonicalGenderValues() {
        assertEquals("MALE", converter.convertToDatabaseColumn(Patient.Gender.MALE));
        assertEquals("FEMALE", converter.convertToDatabaseColumn(Patient.Gender.FEMALE));
    }

    @Test
    void rejectsUnknownGenderValue() {
        assertThrows(IllegalArgumentException.class,
                () -> converter.convertToEntityAttribute("unknown"));
    }
}
