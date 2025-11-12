package com.hospital.common.dto;

import com.hospital.common.enums.AppointmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentEvent {
    private UUID appointmentId;
    private UUID patientId;
    private UUID doctorId;
    private LocalDateTime appointmentDate;
    private AppointmentStatus status;
    private String eventType; // APPOINTMENT_BOOKED, APPOINTMENT_CANCELLED, etc.
    private UUID bookedBy;
}

