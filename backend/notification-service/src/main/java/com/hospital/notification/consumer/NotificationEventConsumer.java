package com.hospital.notification.consumer;

import com.hospital.common.dto.AppointmentEvent;
import com.hospital.common.dto.BillingEvent;
import com.hospital.common.dto.NotificationEvent;
import com.hospital.notification.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationEventConsumer {

    private final EmailService emailService;

    @KafkaListener(topics = "appointment-events", groupId = "notification-service-group")
    public void consumeAppointmentEvent(AppointmentEvent event) {
        log.info("Received appointment event: {}", event);

        if ("APPOINTMENT_BOOKED".equals(event.getEventType())) {
            Map<String, Object> data = new HashMap<>();
            data.put("appointmentDate", event.getAppointmentDate());
            data.put("appointmentId", event.getAppointmentId());

            NotificationEvent notificationEvent = NotificationEvent.builder()
                    .userId(event.getPatientId())
                    .notificationType("APPOINTMENT_CONFIRMATION")
                    .data(data)
                    .build();

            // In real app, fetch patient email from patient service
            emailService.sendTemplatedEmail("patient@example.com",
                    "APPOINTMENT_CONFIRMATION", data);
        }
    }

    @KafkaListener(topics = "billing-events", groupId = "notification-service-group")
    public void consumeBillingEvent(BillingEvent event) {
        log.info("Received billing event: {}", event);

        if ("INVOICE_GENERATED".equals(event.getEventType())) {
            Map<String, Object> data = new HashMap<>();
            data.put("appointmentId", event.getAppointmentId());
            data.put("amount", event.getAmount());

            NotificationEvent notificationEvent = NotificationEvent.builder()
                    .userId(event.getPatientId())
                    .notificationType("INVOICE_GENERATED")
                    .data(data)
                    .build();

            // In real app, fetch patient email from patient service
            emailService.sendTemplatedEmail("patient@example.com",
                    "INVOICE_GENERATED", data);
        }
    }
}

