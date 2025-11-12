package com.hospital.billing.client;

import com.hospital.common.proto.DoctorProto.*;
import com.hospital.common.proto.DoctorServiceGrpc;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class DoctorGrpcClient {

    @GrpcClient("doctor-service")
    private DoctorServiceGrpc.DoctorServiceBlockingStub doctorServiceStub;

    public BigDecimal getConsultationFee(UUID doctorId) {
        try {
            GetConsultationFeeRequest request = GetConsultationFeeRequest.newBuilder()
                    .setDoctorId(doctorId.toString())
                    .build();

            ConsultationFeeResponse response = doctorServiceStub.getConsultationFee(request);
            return BigDecimal.valueOf(response.getFee());
        } catch (Exception e) {
            log.error("Error getting consultation fee via gRPC: {}", e.getMessage());
            // Fallback to default fee if gRPC call fails
            return BigDecimal.valueOf(500.00);
        }
    }
}

