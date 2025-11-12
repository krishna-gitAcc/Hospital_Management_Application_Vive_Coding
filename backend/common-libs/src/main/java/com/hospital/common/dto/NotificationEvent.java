package com.hospital.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationEvent {
    private UUID userId;
    private String email;
    private String notificationType; // APPOINTMENT_CONFIRMATION, INVOICE_GENERATED, etc.
    private String subject;
    private String template;
    private Map<String, Object> data;
}

