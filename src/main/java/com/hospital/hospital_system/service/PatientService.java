package com.hospital.hospital_system.service;

import com.hospital.hospital_system.model.Patient;
import com.hospital.hospital_system.repository.PatientRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    @Autowired
    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    public Patient getPatientById(Long id) {
        if (patientRepository.existsById(id)) {
            return patientRepository.findById(id).get();
        } else {
            throw new EntityNotFoundException("Patient not found: " + id);
        }
    }

    @Transactional
    public Patient createPatient(Patient patient) {
        return patientRepository.save(patient);
    }

    @Transactional
    public Patient updatePatient(Patient patient) {
        return patientRepository.save(patient);
    }

    @Transactional
    public void deletePatientById(Long id) {
        patientRepository.deleteById(id);
    }
}
