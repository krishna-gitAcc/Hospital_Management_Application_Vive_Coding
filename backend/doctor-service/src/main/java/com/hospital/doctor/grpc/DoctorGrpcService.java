package com.hospital.doctor.grpc;

import com.hospital.common.proto.DoctorProto.*;
import com.hospital.common.proto.DoctorServiceGrpc;
import com.hospital.doctor.entity.Doctor;
import com.hospital.doctor.repository.DoctorRepository;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import java.util.UUID;

@GrpcService
@RequiredArgsConstructor
public class DoctorGrpcService extends DoctorServiceGrpc.DoctorServiceImplBase {

    private final DoctorRepository doctorRepository;

    @Override
    public void getDoctorById(GetDoctorRequest request, StreamObserver<DoctorResponse> responseObserver) {
        try {
            UUID doctorId = UUID.fromString(request.getDoctorId());
            Optional<Doctor> doctorOpt = doctorRepository.findById(doctorId);

            if (doctorOpt.isPresent()) {
                Doctor doctor = doctorOpt.get();
                DoctorResponse response = buildDoctorResponse(doctor);
                responseObserver.onNext(response);
            } else {
                responseObserver.onError(new RuntimeException("Doctor not found"));
            }
        } catch (Exception e) {
            responseObserver.onError(e);
        } finally {
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getDoctorByUserId(GetDoctorByUserIdRequest request, StreamObserver<DoctorResponse> responseObserver) {
        try {
            UUID userId = UUID.fromString(request.getUserId());
            Optional<Doctor> doctorOpt = doctorRepository.findByUserId(userId);

            if (doctorOpt.isPresent()) {
                Doctor doctor = doctorOpt.get();
                DoctorResponse response = buildDoctorResponse(doctor);
                responseObserver.onNext(response);
            } else {
                responseObserver.onError(new RuntimeException("Doctor not found"));
            }
        } catch (Exception e) {
            responseObserver.onError(e);
        } finally {
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getConsultationFee(GetConsultationFeeRequest request, StreamObserver<ConsultationFeeResponse> responseObserver) {
        try {
            UUID doctorId = UUID.fromString(request.getDoctorId());
            Optional<Doctor> doctorOpt = doctorRepository.findById(doctorId);

            if (doctorOpt.isPresent()) {
                Doctor doctor = doctorOpt.get();
                ConsultationFeeResponse response = ConsultationFeeResponse.newBuilder()
                        .setFee(doctor.getConsultationFee() != null ? doctor.getConsultationFee() : 0.0)
                        .setCurrency("USD")
                        .build();
                responseObserver.onNext(response);
            } else {
                responseObserver.onError(new RuntimeException("Doctor not found"));
            }
        } catch (Exception e) {
            responseObserver.onError(e);
        } finally {
            responseObserver.onCompleted();
        }
    }

    @Override
    public void checkAvailability(CheckAvailabilityRequest request, StreamObserver<AvailabilityResponse> responseObserver) {
        try {
            UUID doctorId = UUID.fromString(request.getDoctorId());
            Optional<Doctor> doctorOpt = doctorRepository.findById(doctorId);

            if (doctorOpt.isPresent()) {
                Doctor doctor = doctorOpt.get();
                LocalDate date = LocalDate.parse(request.getDate());
                LocalTime time = LocalTime.parse(request.getTime());

                // Simple availability check
                boolean available = doctor.getAvailableFrom() != null &&
                                  doctor.getAvailableTo() != null &&
                                  !time.isBefore(doctor.getAvailableFrom()) &&
                                  !time.isAfter(doctor.getAvailableTo());

                String dayOfWeek = date.getDayOfWeek().name();
                if (doctor.getAvailableDays() != null && !doctor.getAvailableDays().contains(dayOfWeek)) {
                    available = false;
                }

                AvailabilityResponse response = AvailabilityResponse.newBuilder()
                        .setAvailable(available)
                        .setMessage(available ? "Doctor is available" : "Doctor is not available at this time")
                        .build();
                responseObserver.onNext(response);
            } else {
                AvailabilityResponse response = AvailabilityResponse.newBuilder()
                        .setAvailable(false)
                        .setMessage("Doctor not found")
                        .build();
                responseObserver.onNext(response);
            }
        } catch (Exception e) {
            responseObserver.onError(e);
        } finally {
            responseObserver.onCompleted();
        }
    }

    private DoctorResponse buildDoctorResponse(Doctor doctor) {
        DoctorResponse.Builder builder = DoctorResponse.newBuilder()
                .setId(doctor.getId().toString())
                .setUserId(doctor.getUserId().toString())
                .setName(doctor.getName())
                .setSpecialization(doctor.getSpecialization());

        if (doctor.getContact() != null) {
            builder.setContact(doctor.getContact());
        }
        if (doctor.getQualification() != null) {
            builder.setQualification(doctor.getQualification());
        }
        if (doctor.getExperience() != null) {
            builder.setExperience(doctor.getExperience());
        }
        if (doctor.getAvailableFrom() != null) {
            builder.setAvailableFrom(doctor.getAvailableFrom().toString());
        }
        if (doctor.getAvailableTo() != null) {
            builder.setAvailableTo(doctor.getAvailableTo().toString());
        }
        if (doctor.getAvailableDays() != null) {
            builder.addAllAvailableDays(doctor.getAvailableDays());
        }
        if (doctor.getConsultationFee() != null) {
            builder.setConsultationFee(doctor.getConsultationFee());
        }

        return builder.build();
    }
}

