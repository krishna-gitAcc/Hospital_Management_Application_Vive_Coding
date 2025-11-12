package com.hospital.patient.service;

import com.hospital.common.dto.PatientDTO;
import com.hospital.common.enums.Gender;
import com.hospital.patient.entity.Patient;
import com.hospital.patient.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private PatientService patientService;

    private Patient testPatient;
    private PatientDTO testPatientDTO;

    @BeforeEach
    void setUp() {
        UUID patientId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        testPatient = Patient.builder()
                .id(patientId)
                .userId(userId)
                .name("John Doe")
                .age(30)
                .gender(Gender.MALE)
                .contact("1234567890")
                .dateOfBirth(LocalDate.of(1993, 1, 1))
                .build();

        testPatientDTO = PatientDTO.builder()
                .userId(userId)
                .name("John Doe")
                .age(30)
                .gender(Gender.MALE)
                .contact("1234567890")
                .dateOfBirth(LocalDate.of(1993, 1, 1))
                .build();
    }

    @Test
    void testCreatePatient_Success() {
        when(patientRepository.save(any(Patient.class))).thenReturn(testPatient);

        PatientDTO result = patientService.createPatient(testPatientDTO);

        assertNotNull(result);
        assertEquals(testPatient.getName(), result.getName());
        assertEquals(testPatient.getAge(), result.getAge());
        verify(patientRepository, times(1)).save(any(Patient.class));
    }

    @Test
    void testGetPatientById_Success() {
        when(patientRepository.findById(any(UUID.class))).thenReturn(Optional.of(testPatient));

        PatientDTO result = patientService.getPatientById(testPatient.getId());

        assertNotNull(result);
        assertEquals(testPatient.getId(), result.getId());
        assertEquals(testPatient.getName(), result.getName());
    }

    @Test
    void testGetPatientById_NotFound() {
        when(patientRepository.findById(any(UUID.class))).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            patientService.getPatientById(UUID.randomUUID());
        });
    }

    @Test
    void testUpdatePatient_Success() {
        when(patientRepository.findById(any(UUID.class))).thenReturn(Optional.of(testPatient));
        when(patientRepository.save(any(Patient.class))).thenReturn(testPatient);

        testPatientDTO.setName("Jane Doe");
        PatientDTO result = patientService.updatePatient(testPatient.getId(), testPatientDTO);

        assertNotNull(result);
        verify(patientRepository, times(1)).save(any(Patient.class));
    }
}

