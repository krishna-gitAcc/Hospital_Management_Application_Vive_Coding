package com.hospital.patient.grpc;

import com.hospital.common.proto.PatientProto.*;
import com.hospital.common.proto.PatientServiceGrpc;
import com.hospital.patient.entity.Patient;
import com.hospital.patient.repository.PatientRepository;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.Optional;
import java.util.UUID;

@GrpcService
@RequiredArgsConstructor
public class PatientGrpcService extends PatientServiceGrpc.PatientServiceImplBase {

    private final PatientRepository patientRepository;

    @Override
    public void getPatientById(GetPatientRequest request, StreamObserver<PatientResponse> responseObserver) {
        try {
            UUID patientId = UUID.fromString(request.getPatientId());
            Optional<Patient> patientOpt = patientRepository.findById(patientId);

            if (patientOpt.isPresent()) {
                Patient patient = patientOpt.get();
                PatientResponse response = buildPatientResponse(patient);
                responseObserver.onNext(response);
            } else {
                responseObserver.onError(new RuntimeException("Patient not found"));
            }
        } catch (Exception e) {
            responseObserver.onError(e);
        } finally {
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getPatientByUserId(GetPatientByUserIdRequest request, StreamObserver<PatientResponse> responseObserver) {
        try {
            UUID userId = UUID.fromString(request.getUserId());
            Optional<Patient> patientOpt = patientRepository.findByUserId(userId);

            if (patientOpt.isPresent()) {
                Patient patient = patientOpt.get();
                PatientResponse response = buildPatientResponse(patient);
                responseObserver.onNext(response);
            } else {
                responseObserver.onError(new RuntimeException("Patient not found"));
            }
        } catch (Exception e) {
            responseObserver.onError(e);
        } finally {
            responseObserver.onCompleted();
        }
    }

    @Override
    public void validatePatient(ValidatePatientRequest request, StreamObserver<ValidatePatientResponse> responseObserver) {
        try {
            UUID patientId = UUID.fromString(request.getPatientId());
            Optional<Patient> patientOpt = patientRepository.findById(patientId);

            if (patientOpt.isPresent()) {
                Patient patient = patientOpt.get();
                ValidatePatientResponse response = ValidatePatientResponse.newBuilder()
                        .setValid(true)
                        .setMessage("Patient is valid")
                        .setPatient(buildPatientResponse(patient))
                        .build();
                responseObserver.onNext(response);
            } else {
                ValidatePatientResponse response = ValidatePatientResponse.newBuilder()
                        .setValid(false)
                        .setMessage("Patient not found")
                        .build();
                responseObserver.onNext(response);
            }
        } catch (Exception e) {
            ValidatePatientResponse response = ValidatePatientResponse.newBuilder()
                    .setValid(false)
                    .setMessage("Error validating patient: " + e.getMessage())
                    .build();
            responseObserver.onNext(response);
        } finally {
            responseObserver.onCompleted();
        }
    }

    private PatientResponse buildPatientResponse(Patient patient) {
        PatientResponse.Builder builder = PatientResponse.newBuilder()
                .setId(patient.getId().toString())
                .setUserId(patient.getUserId().toString())
                .setName(patient.getName());

        if (patient.getAge() != null) {
            builder.setAge(patient.getAge());
        }
        if (patient.getGender() != null) {
            builder.setGender(patient.getGender().name());
        }
        if (patient.getContact() != null) {
            builder.setContact(patient.getContact());
        }
        if (patient.getAddress() != null) {
            builder.setAddress(patient.getAddress());
        }
        if (patient.getDateOfBirth() != null) {
            builder.setDateOfBirth(patient.getDateOfBirth().toString());
        }
        if (patient.getBloodGroup() != null) {
            builder.setBloodGroup(patient.getBloodGroup());
        }
        if (patient.getMedicalHistory() != null) {
            builder.setMedicalHistory(patient.getMedicalHistory());
        }

        return builder.build();
    }
}

