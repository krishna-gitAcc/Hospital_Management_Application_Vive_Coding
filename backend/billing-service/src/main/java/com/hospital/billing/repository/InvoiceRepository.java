package com.hospital.billing.repository;

import com.hospital.billing.entity.Invoice;
import com.hospital.common.enums.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {
    List<Invoice> findByAppointmentId(UUID appointmentId);
    List<Invoice> findByStatus(InvoiceStatus status);
}

