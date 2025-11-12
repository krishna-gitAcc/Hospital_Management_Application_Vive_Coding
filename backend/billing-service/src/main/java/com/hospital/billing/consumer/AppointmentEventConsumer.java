package com.hospital.billing.consumer;

import com.hospital.billing.service.BillingService;
import com.hospital.common.dto.AppointmentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AppointmentEventConsumer {

    private final BillingService billingService;

    @KafkaListener(topics = "appointment-events", groupId = "billing-service-group")
    public void consumeAppointmentEvent(AppointmentEvent event) {
        log.info("Received appointment event: {}", event);

        if ("APPOINTMENT_BOOKED".equals(event.getEventType())) {
            billingService.processAppointmentBooking(event);
        }
    }
}

