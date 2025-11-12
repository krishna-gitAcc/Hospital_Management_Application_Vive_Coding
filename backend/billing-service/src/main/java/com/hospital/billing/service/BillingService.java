package com.hospital.billing.service;

import com.hospital.billing.client.DoctorGrpcClient;
import com.hospital.billing.entity.Invoice;
import com.hospital.billing.repository.InvoiceRepository;
import com.hospital.common.dto.AppointmentEvent;
import com.hospital.common.dto.BillingEvent;
import com.hospital.common.dto.InvoiceDTO;
import com.hospital.common.enums.InvoiceStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BillingService {

    private final InvoiceRepository invoiceRepository;
    private final KafkaTemplate<String, BillingEvent> kafkaTemplate;
    private final DoctorGrpcClient doctorGrpcClient;

    @Transactional
    public void processAppointmentBooking(AppointmentEvent event) {
        // Synchronous call via gRPC to get consultation fee from doctor service
        BigDecimal amount = doctorGrpcClient.getConsultationFee(event.getDoctorId());
        log.info("Retrieved consultation fee via gRPC: {} for doctor: {}", amount, event.getDoctorId());

        Invoice invoice = Invoice.builder()
                .appointmentId(event.getAppointmentId())
                .amount(amount)
                .status(InvoiceStatus.PENDING)
                .issuedAt(LocalDateTime.now())
                .issuedBy(event.getBookedBy())
                .build();

        invoice = invoiceRepository.save(invoice);

        // Publish billing event
        BillingEvent billingEvent = BillingEvent.builder()
                .invoiceId(invoice.getId())
                .appointmentId(event.getAppointmentId())
                .patientId(event.getPatientId())
                .amount(invoice.getAmount())
                .eventType("INVOICE_GENERATED")
                .build();

        kafkaTemplate.send("billing-events", billingEvent);
    }

    public InvoiceDTO getInvoiceById(UUID id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));
        return mapToDTO(invoice);
    }

    public List<InvoiceDTO> getInvoicesByAppointmentId(UUID appointmentId) {
        return invoiceRepository.findByAppointmentId(appointmentId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public InvoiceDTO updateInvoiceStatus(UUID id, InvoiceStatus status) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

        invoice.setStatus(status);
        if (status == InvoiceStatus.PAID) {
            invoice.setPaidAt(LocalDateTime.now());
        }

        invoice = invoiceRepository.save(invoice);

        // Publish event
        BillingEvent billingEvent = BillingEvent.builder()
                .invoiceId(invoice.getId())
                .appointmentId(invoice.getAppointmentId())
                .amount(invoice.getAmount())
                .eventType("PAYMENT_RECEIVED")
                .build();

        kafkaTemplate.send("billing-events", billingEvent);

        return mapToDTO(invoice);
    }

    private InvoiceDTO mapToDTO(Invoice invoice) {
        return InvoiceDTO.builder()
                .id(invoice.getId())
                .appointmentId(invoice.getAppointmentId())
                .amount(invoice.getAmount())
                .status(invoice.getStatus())
                .issuedAt(invoice.getIssuedAt())
                .paidAt(invoice.getPaidAt())
                .issuedBy(invoice.getIssuedBy())
                .build();
    }
}

