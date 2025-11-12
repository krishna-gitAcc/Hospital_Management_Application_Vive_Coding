package com.hospital.appointment.service;

import com.hospital.appointment.entity.Appointment;
import com.hospital.appointment.repository.AppointmentRepository;
import com.hospital.common.dto.AppointmentDTO;
import com.hospital.common.enums.AppointmentStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private KafkaTemplate<String, com.hospital.common.dto.AppointmentEvent> kafkaTemplate;

    @InjectMocks
    private AppointmentService appointmentService;

    private Appointment testAppointment;
    private AppointmentDTO testAppointmentDTO;

    @BeforeEach
    void setUp() {
        UUID appointmentId = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID doctorId = UUID.randomUUID();

        testAppointment = Appointment.builder()
                .id(appointmentId)
                .patientId(patientId)
                .doctorId(doctorId)
                .appointmentDate(LocalDateTime.now().plusDays(1))
                .status(AppointmentStatus.BOOKED)
                .bookedBy(patientId)
                .build();

        testAppointmentDTO = AppointmentDTO.builder()
                .patientId(patientId)
                .doctorId(doctorId)
                .appointmentDate(LocalDateTime.now().plusDays(1))
                .status(AppointmentStatus.BOOKED)
                .bookedBy(patientId)
                .build();
    }

    @Test
    void testCreateAppointment_Success() {
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(testAppointment);
        doNothing().when(kafkaTemplate).send(eq("appointment-events"), any());

        AppointmentDTO result = appointmentService.createAppointment(testAppointmentDTO);

        assertNotNull(result);
        assertEquals(testAppointment.getPatientId(), result.getPatientId());
        verify(appointmentRepository, times(1)).save(any(Appointment.class));
        verify(kafkaTemplate, times(1)).send(eq("appointment-events"), any());
    }

    @Test
    void testUpdateAppointmentStatus_Success() {
        when(appointmentRepository.findById(any(UUID.class))).thenReturn(Optional.of(testAppointment));
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(testAppointment);
        doNothing().when(kafkaTemplate).send(eq("appointment-events"), any());

        AppointmentDTO result = appointmentService.updateAppointmentStatus(
                testAppointment.getId(), AppointmentStatus.CONFIRMED);

        assertNotNull(result);
        verify(appointmentRepository, times(1)).save(any(Appointment.class));
        verify(kafkaTemplate, times(1)).send(eq("appointment-events"), any());
    }
}

