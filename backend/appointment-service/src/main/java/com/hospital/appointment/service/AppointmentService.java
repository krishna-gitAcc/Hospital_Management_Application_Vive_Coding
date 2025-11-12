package com.hospital.appointment.service;

import com.hospital.appointment.client.DoctorGrpcClient;
import com.hospital.appointment.client.PatientGrpcClient;
import com.hospital.appointment.entity.Appointment;
import com.hospital.appointment.repository.AppointmentRepository;
import com.hospital.common.dto.AppointmentDTO;
import com.hospital.common.dto.AppointmentEvent;
import com.hospital.common.enums.AppointmentStatus;
import com.hospital.common.proto.DoctorProto.AvailabilityResponse;
import com.hospital.common.proto.PatientProto.ValidatePatientResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final KafkaTemplate<String, AppointmentEvent> kafkaTemplate;
    private final DoctorGrpcClient doctorGrpcClient;
    private final PatientGrpcClient patientGrpcClient;

    @Transactional
    public AppointmentDTO createAppointment(AppointmentDTO appointmentDTO) {
        // Synchronous validation using gRPC
        // 1. Validate patient exists
        ValidatePatientResponse patientValidation = patientGrpcClient.validatePatient(appointmentDTO.getPatientId());
        if (!patientValidation.getValid()) {
            throw new RuntimeException("Invalid patient: " + patientValidation.getMessage());
        }

        // 2. Check doctor availability
        String dateStr = appointmentDTO.getAppointmentDate().toLocalDate().toString();
        String timeStr = appointmentDTO.getAppointmentDate().toLocalTime().format(DateTimeFormatter.ISO_LOCAL_TIME);
        AvailabilityResponse availability = doctorGrpcClient.checkAvailability(
                appointmentDTO.getDoctorId(), dateStr, timeStr);

        if (!availability.getAvailable()) {
            throw new RuntimeException("Doctor not available: " + availability.getMessage());
        }

        log.info("Patient and doctor validated via gRPC, proceeding with appointment creation");
        Appointment appointment = Appointment.builder()
                .patientId(appointmentDTO.getPatientId())
                .doctorId(appointmentDTO.getDoctorId())
                .appointmentDate(appointmentDTO.getAppointmentDate())
                .status(appointmentDTO.getStatus() != null ?
                        appointmentDTO.getStatus() : AppointmentStatus.BOOKED)
                .reason(appointmentDTO.getReason())
                .notes(appointmentDTO.getNotes())
                .bookedBy(appointmentDTO.getBookedBy())
                .build();

        appointment = appointmentRepository.save(appointment);

        // Publish event to Kafka
        AppointmentEvent event = AppointmentEvent.builder()
                .appointmentId(appointment.getId())
                .patientId(appointment.getPatientId())
                .doctorId(appointment.getDoctorId())
                .appointmentDate(appointment.getAppointmentDate())
                .status(appointment.getStatus())
                .eventType("APPOINTMENT_BOOKED")
                .bookedBy(appointment.getBookedBy())
                .build();

        kafkaTemplate.send("appointment-events", event);

        return mapToDTO(appointment);
    }

    public AppointmentDTO getAppointmentById(UUID id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));
        return mapToDTO(appointment);
    }

    public List<AppointmentDTO> getAppointmentsByPatientId(UUID patientId) {
        return appointmentRepository.findByPatientId(patientId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<AppointmentDTO> getAppointmentsByDoctorId(UUID doctorId) {
        return appointmentRepository.findByDoctorId(doctorId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public AppointmentDTO updateAppointmentStatus(UUID id, AppointmentStatus status) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        appointment.setStatus(status);
        appointment = appointmentRepository.save(appointment);

        // Publish event
        AppointmentEvent event = AppointmentEvent.builder()
                .appointmentId(appointment.getId())
                .patientId(appointment.getPatientId())
                .doctorId(appointment.getDoctorId())
                .appointmentDate(appointment.getAppointmentDate())
                .status(appointment.getStatus())
                .eventType("APPOINTMENT_" + status.name())
                .bookedBy(appointment.getBookedBy())
                .build();

        kafkaTemplate.send("appointment-events", event);

        return mapToDTO(appointment);
    }

    private AppointmentDTO mapToDTO(Appointment appointment) {
        return AppointmentDTO.builder()
                .id(appointment.getId())
                .patientId(appointment.getPatientId())
                .doctorId(appointment.getDoctorId())
                .appointmentDate(appointment.getAppointmentDate())
                .status(appointment.getStatus())
                .reason(appointment.getReason())
                .notes(appointment.getNotes())
                .bookedBy(appointment.getBookedBy())
                .build();
    }
}

