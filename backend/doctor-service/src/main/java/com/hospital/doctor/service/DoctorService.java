package com.hospital.doctor.service;

import com.hospital.common.dto.DoctorDTO;
import com.hospital.doctor.entity.Doctor;
import com.hospital.doctor.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;

    @Transactional
    public DoctorDTO createDoctor(DoctorDTO doctorDTO) {
        Doctor doctor = Doctor.builder()
                .userId(doctorDTO.getUserId())
                .name(doctorDTO.getName())
                .specialization(doctorDTO.getSpecialization())
                .contact(doctorDTO.getContact())
                .qualification(doctorDTO.getQualification())
                .experience(doctorDTO.getExperience())
                .availableFrom(doctorDTO.getAvailableFrom())
                .availableTo(doctorDTO.getAvailableTo())
                .availableDays(doctorDTO.getAvailableDays())
                .consultationFee(doctorDTO.getConsultationFee())
                .build();

        doctor = doctorRepository.save(doctor);
        return mapToDTO(doctor);
    }

    public DoctorDTO getDoctorById(UUID id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));
        return mapToDTO(doctor);
    }

    public List<DoctorDTO> getAllDoctors() {
        return doctorRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<DoctorDTO> getDoctorsBySpecialization(String specialization) {
        return doctorRepository.findBySpecialization(specialization).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public DoctorDTO updateDoctor(UUID id, DoctorDTO doctorDTO) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        doctor.setName(doctorDTO.getName());
        doctor.setSpecialization(doctorDTO.getSpecialization());
        doctor.setContact(doctorDTO.getContact());
        doctor.setQualification(doctorDTO.getQualification());
        doctor.setExperience(doctorDTO.getExperience());
        doctor.setAvailableFrom(doctorDTO.getAvailableFrom());
        doctor.setAvailableTo(doctorDTO.getAvailableTo());
        doctor.setAvailableDays(doctorDTO.getAvailableDays());
        doctor.setConsultationFee(doctorDTO.getConsultationFee());

        doctor = doctorRepository.save(doctor);
        return mapToDTO(doctor);
    }

    private DoctorDTO mapToDTO(Doctor doctor) {
        return DoctorDTO.builder()
                .id(doctor.getId())
                .userId(doctor.getUserId())
                .name(doctor.getName())
                .specialization(doctor.getSpecialization())
                .contact(doctor.getContact())
                .qualification(doctor.getQualification())
                .experience(doctor.getExperience())
                .availableFrom(doctor.getAvailableFrom())
                .availableTo(doctor.getAvailableTo())
                .availableDays(doctor.getAvailableDays())
                .consultationFee(doctor.getConsultationFee())
                .build();
    }
}

