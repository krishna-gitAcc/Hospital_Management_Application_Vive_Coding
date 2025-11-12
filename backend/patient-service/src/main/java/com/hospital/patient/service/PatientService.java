package com.hospital.patient.service;

import com.hospital.common.dto.PatientDTO;
import com.hospital.patient.entity.Patient;
import com.hospital.patient.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;

    @Transactional
    public PatientDTO createPatient(PatientDTO patientDTO) {
        Patient patient = Patient.builder()
                .userId(patientDTO.getUserId())
                .name(patientDTO.getName())
                .age(patientDTO.getAge())
                .gender(patientDTO.getGender())
                .contact(patientDTO.getContact())
                .address(patientDTO.getAddress())
                .dateOfBirth(patientDTO.getDateOfBirth())
                .bloodGroup(patientDTO.getBloodGroup())
                .medicalHistory(patientDTO.getMedicalHistory())
                .build();

        patient = patientRepository.save(patient);
        return mapToDTO(patient);
    }

    public PatientDTO getPatientById(UUID id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found"));
        return mapToDTO(patient);
    }

    public PatientDTO getPatientByUserId(UUID userId) {
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Patient not found"));
        return mapToDTO(patient);
    }

    public List<PatientDTO> getAllPatients() {
        return patientRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public PatientDTO updatePatient(UUID id, PatientDTO patientDTO) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        patient.setName(patientDTO.getName());
        patient.setAge(patientDTO.getAge());
        patient.setGender(patientDTO.getGender());
        patient.setContact(patientDTO.getContact());
        patient.setAddress(patientDTO.getAddress());
        patient.setDateOfBirth(patientDTO.getDateOfBirth());
        patient.setBloodGroup(patientDTO.getBloodGroup());
        patient.setMedicalHistory(patientDTO.getMedicalHistory());

        patient = patientRepository.save(patient);
        return mapToDTO(patient);
    }

    @Transactional
    public void deletePatient(UUID id) {
        patientRepository.deleteById(id);
    }

    private PatientDTO mapToDTO(Patient patient) {
        return PatientDTO.builder()
                .id(patient.getId())
                .userId(patient.getUserId())
                .name(patient.getName())
                .age(patient.getAge())
                .gender(patient.getGender())
                .contact(patient.getContact())
                .address(patient.getAddress())
                .dateOfBirth(patient.getDateOfBirth())
                .bloodGroup(patient.getBloodGroup())
                .medicalHistory(patient.getMedicalHistory())
                .build();
    }
}

