package com.hospital.appointment.client;

import com.hospital.common.proto.PatientProto.*;
import com.hospital.common.proto.PatientServiceGrpc;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class PatientGrpcClient {

    @GrpcClient("patient-service")
    private PatientServiceGrpc.PatientServiceBlockingStub patientServiceStub;

    public PatientResponse getPatientById(UUID patientId) {
        try {
            GetPatientRequest request = GetPatientRequest.newBuilder()
                    .setPatientId(patientId.toString())
                    .build();

            return patientServiceStub.getPatientById(request);
        } catch (Exception e) {
            log.error("Error calling patient service via gRPC: {}", e.getMessage());
            throw new RuntimeException("Failed to get patient information", e);
        }
    }

    public ValidatePatientResponse validatePatient(UUID patientId) {
        try {
            ValidatePatientRequest request = ValidatePatientRequest.newBuilder()
                    .setPatientId(patientId.toString())
                    .build();

            return patientServiceStub.validatePatient(request);
        } catch (Exception e) {
            log.error("Error validating patient via gRPC: {}", e.getMessage());
            throw new RuntimeException("Failed to validate patient", e);
        }
    }
}

