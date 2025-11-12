package com.hospital.billing.controller;

import com.hospital.billing.service.BillingService;
import com.hospital.common.dto.InvoiceDTO;
import com.hospital.common.enums.InvoiceStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/billing")
@RequiredArgsConstructor
public class BillingController {

    private final BillingService billingService;

    @GetMapping("/invoices/{id}")
    public ResponseEntity<InvoiceDTO> getInvoiceById(@PathVariable UUID id) {
        return ResponseEntity.ok(billingService.getInvoiceById(id));
    }

    @GetMapping("/invoices/appointment/{appointmentId}")
    public ResponseEntity<List<InvoiceDTO>> getInvoicesByAppointment(@PathVariable UUID appointmentId) {
        return ResponseEntity.ok(billingService.getInvoicesByAppointmentId(appointmentId));
    }

    @PutMapping("/invoices/{id}/status")
    public ResponseEntity<InvoiceDTO> updateInvoiceStatus(
            @PathVariable UUID id,
            @RequestParam InvoiceStatus status) {
        return ResponseEntity.ok(billingService.updateInvoiceStatus(id, status));
    }
}

