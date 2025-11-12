package com.hospital.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BillingEvent {
    private UUID invoiceId;
    private UUID appointmentId;
    private UUID patientId;
    private BigDecimal amount;
    private String eventType; // INVOICE_GENERATED, PAYMENT_RECEIVED, etc.
}

