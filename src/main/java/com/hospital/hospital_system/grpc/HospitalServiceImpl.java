package com.hospital.hospital_system.grpc;

import com.hospital.hospital_system.grpc.mapper.DtoConverter;
import com.hospital.hospital_system.model.Hospital;
import com.hospital.hospital_system.model.Patient;
import com.hospital.hospital_system.model.PatientAgeStats;
import com.hospital.hospital_system.model.Registration;
import com.hospital.hospital_system.service.HospitalService;
import com.hospital.hospital_system.service.PatientService;
import com.hospital.hospital_system.service.PatientStatisticsService;
import com.hospital.hospital_system.service.RegistrationService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;

@GrpcService
public class HospitalServiceImpl extends HospitalServiceGrpc.HospitalServiceImplBase {

    private final HospitalService hospitalService;
    private final PatientService patientService;
    private final RegistrationService registrationService;

    public HospitalServiceImpl(HospitalService hospitalService,
                               PatientService patientService,
                               RegistrationService registrationService) {
        this.hospitalService = hospitalService;
        this.patientService = patientService;
        this.registrationService = registrationService;
    }

    // NOTE Hospital RPCs
    @Override
    public void createHospital(CreateHospitalRequest request,
                               StreamObserver<HospitalResponse> response) {
        try {
            Hospital hospital = new Hospital();
            hospital.setName(request.getName());
            hospital.setAddress(request.getAddress());
            hospital.setPhoneNumber(request.getPhoneNumber());
            hospital.setEmail(request.getEmail());
            hospital.setCapacity(request.getCapacity());

            Hospital savedHospital = hospitalService.createHospital(hospital);
            response.onNext(HospitalResponse.newBuilder()
                    .setHospital(DtoConverter.toProto(savedHospital))
                    .build());
            response.onCompleted();
        } catch (Exception e) {
            response.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void getHospital(GetHospitalRequest request,
                            StreamObserver<HospitalResponse> response) {
        hospitalService.getHospitalById(request.getId())
                .ifPresentOrElse(h -> {
                    response.onNext(HospitalResponse.newBuilder()
                            .setHospital(DtoConverter.toProto(h))
                            .build());
                    response.onCompleted();
                }, () -> response.onError(
                        Status.NOT_FOUND.withDescription("Hospital not found").asRuntimeException() ));
    }

    @Override
    public void updateHospital(UpdateHospitalRequest request,
                               StreamObserver<HospitalResponse> responce) {
        try {
            Hospital hospital = new Hospital();
            hospital.setId(request.getId());
            hospital.setName(request.getName());
            hospital.setAddress(request.getAddress());
            hospital.setPhoneNumber(request.getPhoneNumber());
            hospital.setEmail(request.getEmail());
            hospital.setCapacity(request.getCapacity());

            Hospital updatedHospital = hospitalService.updateHospital(hospital);
            responce.onNext(HospitalResponse.newBuilder()
                    .setHospital(DtoConverter.toProto(updatedHospital))
                    .build());
            responce.onCompleted();
        } catch (Exception e) {
            responce.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void deleteHospital(DeleteHospitalRequest request,
                               StreamObserver<DeleteResponse> response) {
        try {
            hospitalService.deleteHospital(request.getId());
            response.onNext(DeleteResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("Deleted hospital " + request.getId())
                    .build());
            response.onCompleted();
        } catch (Exception e) {
            response.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void listHospitals(ListHospitalsRequest request,
                              StreamObserver<ListHospitalsResponse> response) {
        List<Hospital> all = hospitalService.getAllHospitals();
        ListHospitalsResponse.Builder b = ListHospitalsResponse.newBuilder();
        all.forEach(h -> b.addHospitals(DtoConverter.toProto(h)));
        response.onNext(b.build());
        response.onCompleted();
    }

    // NOTE Patient RPCs
    @Override
    public void createPatient(CreatePatientRequest request,
                              StreamObserver<PatientResponse> response) {
        try {
            Patient patient = new Patient();
            patient.setFirstName(request.getFirstName());
            patient.setLastName(request.getLastName());
            patient.setDateOfBirth(LocalDate.parse(request.getDateOfBirth()));
            patient.setGender(request.getGender());
            patient.setPhoneNumber(request.getPhoneNumber());
            patient.setEmail(request.getEmail());
            patient.setAddress(request.getAddress());

            Patient savedPatient = patientService.createPatient(patient);
            response.onNext(PatientResponse.newBuilder()
                    .setPatient(DtoConverter.toProto(savedPatient))
                    .build());
            response.onCompleted();
        } catch (Exception e) {
            response.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }


    @Override
    public void getPatient(GetPatientRequest request,
                           StreamObserver<PatientResponse> response) {
        Patient patient = patientService.getPatientById(request.getId());
        if (patient != null) {
            response.onNext(PatientResponse.newBuilder()
                    .setPatient(DtoConverter.toProto(patient))
                    .build());
            response.onCompleted();
        } else {
            response.onError(Status.NOT_FOUND.withDescription("Patient not found").asRuntimeException());
        }
    }

    @Override
    public void updatePatient(UpdatePatientRequest request,
                              StreamObserver<PatientResponse> response) {
        try {
            Patient patient = new Patient();
            patient.setId(request.getId());
            patient.setFirstName(request.getFirstName());
            patient.setLastName(request.getLastName());
            patient.setDateOfBirth(LocalDate.parse(request.getDateOfBirth()));
            patient.setGender(request.getGender());
            patient.setPhoneNumber(request.getPhoneNumber());
            patient.setEmail(request.getEmail());
            patient.setAddress(request.getAddress());

            Patient updatedPatient = patientService.updatePatient(patient);
            response.onNext(PatientResponse.newBuilder()
                    .setPatient(DtoConverter.toProto(updatedPatient))
                    .build());
            response.onCompleted();
        } catch (Exception e) {
            response.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void deletePatient(DeletePatientRequest request,
                              StreamObserver<DeleteResponse> response) {
        try {
            patientService.deletePatientById(request.getId());
            response.onNext(DeleteResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("Deleted patient " + request.getId())
                    .build());
            response.onCompleted();
        } catch (Exception e) {
            response.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void listPatients(ListPatientsRequest request,
                             StreamObserver<ListPatientsResponse> response) {
        List<Patient> all = patientService.getAllPatients();
        ListPatientsResponse.Builder b = ListPatientsResponse.newBuilder();
        all.forEach(p -> b.addPatients(DtoConverter.toProto(p)));
        response.onNext(b.build());
        response.onCompleted();
    }

    // NOTE Registration RPCs
    @Override
    public void registerPatient(RegisterPatientRequest request,
                                StreamObserver<RegistrationResponse> response) {
        try {
            Registration registration = registrationService.registerPatientInHospital(
                    request.getPatientId(),
                    request.getHospitalId(),
                    LocalDate.parse(request.getRegistrationDate()));
            response.onNext(RegistrationResponse.newBuilder()
                    .setRegistration(DtoConverter.toProto(registration))
                    .build());
            response.onCompleted();
        } catch (Exception e) {
            response.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void listPatientsInHospital(ListPatientsInHospitalRequest request,
                                       StreamObserver<ListPatientsResponse> response) {
        List<Patient> list = registrationService.getPatientsByHospitalId(request.getHospitalId());
        ListPatientsResponse.Builder b = ListPatientsResponse.newBuilder();
        list.forEach(p -> b.addPatients(DtoConverter.toProto(p)));
        response.onNext(b.build());
        response.onCompleted();
    }

    @Override
    public void listHospitalsForPatient(ListHospitalsForPatientRequest request,
                                        StreamObserver<ListHospitalsResponse> response) {
        List<Hospital> list = registrationService.getHospitalsByPatientId(request.getPatientId());
        ListHospitalsResponse.Builder b = ListHospitalsResponse.newBuilder();
        list.forEach(h -> b.addHospitals(DtoConverter.toProto(h)));
        response.onNext(b.build());
        response.onCompleted();
    }

    @Autowired
    private PatientStatisticsService patientStatisticsService;

    @Override
    public void getPatientAgeStats(PatientAgeStatsRequest request,
                                   StreamObserver<PatientAgeStatsResponse> responseObserver) {
        try {
            List<PatientAgeStats> stats;
            if (request.hasSex()) {
                stats = patientStatisticsService.getStatisticsBySex(request.getSex());
            } else {
                stats = patientStatisticsService.getAllStatistics();
            }

            PatientAgeStatsResponse.Builder responseBuilder = PatientAgeStatsResponse.newBuilder();
            for (PatientAgeStats stat : stats) {
                responseBuilder.addStats(PatientAgeStatDto.newBuilder()
                                .setYear(stat.getYear())
                                .setMonth(stat.getMonth())
                                .setSex(stat.getSex())
                                .setAvgAge(stat.getAvgAge())
                                .setPatientCount(stat.getPatientCount())
                                .build()
                );
            }
            responseObserver.onNext(responseBuilder.build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }
}
