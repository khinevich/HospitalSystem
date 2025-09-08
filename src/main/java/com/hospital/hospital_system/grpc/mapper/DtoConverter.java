package com.hospital.hospital_system.grpc.mapper;

import com.hospital.hospital_system.grpc.HospitalDto; // Import generated DTO
import com.hospital.hospital_system.grpc.PatientAgeStatDto;
import com.hospital.hospital_system.grpc.PatientDto;   // Import generated DTO
import com.hospital.hospital_system.grpc.RegistrationDto; // Import generated DTO
import com.hospital.hospital_system.model.Hospital;
import com.hospital.hospital_system.model.Patient;
import com.hospital.hospital_system.model.PatientAgeStats;
import com.hospital.hospital_system.model.Registration;

public final class DtoConverter {

    public static HospitalDto toProto(Hospital hospital) {
        if (hospital == null) {
            return null;
        }
        HospitalDto.Builder builder = HospitalDto.newBuilder();
        return builder
                .setName(hospital.getName() != null ? hospital.getName() : "")
                .setAddress(hospital.getAddress() != null ? hospital.getAddress() : "")
                .setPhoneNumber(hospital.getPhoneNumber() != null ? hospital.getPhoneNumber() : "")
                .setEmail(hospital.getEmail() != null ? hospital.getEmail() : "")
                .setCapacity(hospital.getCapacity())
                .build();
    }

    public static PatientDto toProto(Patient patient) {
        if (patient == null) {
            return null;
        }
        PatientDto.Builder builder = PatientDto.newBuilder();

        return builder
                .setFirstName(patient.getFirstName() != null ? patient.getFirstName() : "")
                .setLastName(patient.getLastName() != null ? patient.getLastName() : "")
                .setDateOfBirth(patient.getDateOfBirth() != null ? patient.getDateOfBirth().toString() : "")
                .setGender(patient.getGender() != null ? patient.getGender() : "")
                .setPhoneNumber(patient.getPhoneNumber() != null ? patient.getPhoneNumber() : "")
                .setEmail(patient.getEmail() != null ? patient.getEmail() : "")
                .setAddress(patient.getAddress() != null ? patient.getAddress() : "")
                .build();
    }

    public static RegistrationDto toProto(Registration reg) {
        if (reg == null) {
            return null;
        }
        RegistrationDto.Builder builder = RegistrationDto.newBuilder();
        return builder
                .setId(reg.getId())
                .setPatientId(reg.getPatient().getId())
                .setHospitalId(reg.getHospital().getId())
                .setRegistrationDate(reg.getRegistrationDate().toString())
                .build();
    }

    public static PatientAgeStatDto toProto(PatientAgeStats stat) {
        return PatientAgeStatDto.newBuilder()
                .setYear(stat.getYear())
                .setMonth(stat.getMonth())
                .setSex(stat.getSex())
                .setAvgAge(stat.getAvgAge())
                .setPatientCount(stat.getPatientCount())
                .build();
    }
}
