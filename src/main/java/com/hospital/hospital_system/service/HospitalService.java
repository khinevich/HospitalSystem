package com.hospital.hospital_system.service;

import com.hospital.hospital_system.model.Hospital;
import com.hospital.hospital_system.repository.HospitalRepository;
import com.hospital.hospital_system.repository.PatientRepository;
import com.hospital.hospital_system.repository.RegistrationRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class HospitalService {

    private final HospitalRepository hospitalRepository;
    private final PatientRepository patientRepository;
    private final RegistrationRepository registrationRepository;

    @Autowired
    public HospitalService(HospitalRepository hospitalRepository, PatientRepository patientRepository, RegistrationRepository registrationRepository) {
        this.hospitalRepository = hospitalRepository;
        this.patientRepository = patientRepository;
        this.registrationRepository = registrationRepository;
    }

    public List<Hospital> getAllHospitals() {
        return hospitalRepository.findAll();
    }

    public Optional<Hospital> getHospitalById(Long id) {
        return hospitalRepository.findById(id);
    }

    @Transactional
    public Hospital createHospital(Hospital hospital) {
        return hospitalRepository.save(hospital);
    }

    @Transactional
    public Hospital updateHospital(Hospital hospital) {
        return hospitalRepository.save(hospital);
    }

    @Transactional
    public void deleteHospital(Long id) {
        if (!hospitalRepository.existsById(id)) {
            throw new EntityNotFoundException("No such hospital: " + id);
        }
        registrationRepository.deleteAllByHospitalId(id);
        hospitalRepository.deleteById(id);
    }
}
