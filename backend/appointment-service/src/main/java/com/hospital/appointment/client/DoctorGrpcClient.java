package com.hospital.appointment.client;

import com.hospital.common.proto.DoctorProto.*;
import com.hospital.common.proto.DoctorServiceGrpc;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class DoctorGrpcClient {

    @GrpcClient("doctor-service")
    private DoctorServiceGrpc.DoctorServiceBlockingStub doctorServiceStub;

    public DoctorResponse getDoctorById(UUID doctorId) {
        try {
            GetDoctorRequest request = GetDoctorRequest.newBuilder()
                    .setDoctorId(doctorId.toString())
                    .build();

            return doctorServiceStub.getDoctorById(request);
        } catch (Exception e) {
            log.error("Error calling doctor service via gRPC: {}", e.getMessage());
            throw new RuntimeException("Failed to get doctor information", e);
        }
    }

    public ConsultationFeeResponse getConsultationFee(UUID doctorId) {
        try {
            GetConsultationFeeRequest request = GetConsultationFeeRequest.newBuilder()
                    .setDoctorId(doctorId.toString())
                    .build();

            return doctorServiceStub.getConsultationFee(request);
        } catch (Exception e) {
            log.error("Error getting consultation fee via gRPC: {}", e.getMessage());
            throw new RuntimeException("Failed to get consultation fee", e);
        }
    }

    public AvailabilityResponse checkAvailability(UUID doctorId, String date, String time) {
        try {
            CheckAvailabilityRequest request = CheckAvailabilityRequest.newBuilder()
                    .setDoctorId(doctorId.toString())
                    .setDate(date)
                    .setTime(time)
                    .build();

            return doctorServiceStub.checkAvailability(request);
        } catch (Exception e) {
            log.error("Error checking availability via gRPC: {}", e.getMessage());
            throw new RuntimeException("Failed to check doctor availability", e);
        }
    }
}

