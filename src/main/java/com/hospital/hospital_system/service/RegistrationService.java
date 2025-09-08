package com.hospital.hospital_system.service;

import com.hospital.hospital_system.model.Hospital;
import com.hospital.hospital_system.model.Patient;
import com.hospital.hospital_system.model.Registration;
import com.hospital.hospital_system.repository.HospitalRepository;
import com.hospital.hospital_system.repository.PatientRepository;
import com.hospital.hospital_system.repository.RegistrationRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDate;
import java.util.List;

@Service
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final PatientRepository patientRepository;
    private final HospitalRepository hospitalRepository;

    @Autowired
    public RegistrationService(RegistrationRepository registrationRepository,
                               PatientRepository patientRepository,
                               HospitalRepository hospitalRepository) {
        this.registrationRepository = registrationRepository;
        this.patientRepository = patientRepository;
        this.hospitalRepository = hospitalRepository;
    }

    @Transactional
    public Registration registerPatientInHospital(Long patientId, Long hospitalId, LocalDate registrationDate) {
        Patient patient = patientRepository.findById(patientId).orElseThrow(EntityNotFoundException::new);
        Hospital hospital = hospitalRepository.findById(hospitalId).orElse(null);
        if (registrationRepository.findByPatientIdAndHospitalId(patientId, hospitalId).isPresent()) {
            throw new IllegalStateException("Patient" + patientId + " is already registered at hospital "+ hospitalId);
        }
        Registration registration = new Registration();
        registration.setPatient(patient);
        registration.setHospital(hospital);
        registration.setRegistrationDate(registrationDate);
        return registrationRepository.save(registration);
    }

    public List<Hospital> getHospitalsByPatientId(Long patientId) {
        if (!patientRepository.existsById(patientId)) {
            throw new EntityNotFoundException("Patient not found");
        }
        return registrationRepository.findHospitalsByPatientId(patientId);
    }

    public List<Patient> getPatientsByHospitalId(Long hospitalId) {
        if (!hospitalRepository.existsById(hospitalId)) {
            throw new EntityNotFoundException("Hospital not found");
        }
        return registrationRepository.findPatientsByHospitalId(hospitalId);
    }
}
