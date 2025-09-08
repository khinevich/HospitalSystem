package com.hospital.hospital_system.IntegrationTests;

import com.hospital.hospital_system.config.TestConfig;
import com.hospital.hospital_system.model.Hospital;
import com.hospital.hospital_system.model.Patient;
import com.hospital.hospital_system.model.Registration;
import com.hospital.hospital_system.repository.HospitalRepository;
import com.hospital.hospital_system.repository.PatientRepository;
import com.hospital.hospital_system.repository.RegistrationRepository;
import com.hospital.hospital_system.service.RegistrationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {"spring.profiles.active=test"})
@Import(TestConfig.class)
@Transactional
class RegistrationServiceIntegrationTest {

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private PatientRepository        patientRepository;
    @Autowired
    private HospitalRepository       hospitalRepository;
    @Autowired
    private RegistrationRepository   registrationRepository;

    @Test
    @DisplayName("Register a patient in a hospital")
    void registerPatientInHospitalTest() {

        Patient  patient  = new Patient();
        patient.setFirstName("Max");
        patient.setLastName("Mustermann");
        patient.setDateOfBirth(LocalDate.of(1992, 3, 15));
        patientRepository.save(patient);

        Hospital hospital = new Hospital();
        hospital.setName("Klinikum Großhaden");
        hospital.setAddress("Somewhere in Munich");
        hospital.setCapacity(150);
        hospitalRepository.save(hospital);

        LocalDate registrationDate = LocalDate.of(2025, 5, 6);

        Registration registration = registrationService
                .registerPatientInHospital(patient.getId(), hospital.getId(), registrationDate);

        assertNotNull(registration.getId(), "Registration exists");
        assertEquals(patient.getId(), registration.getPatient().getId());
        assertEquals(hospital.getId(), registration.getHospital().getId());
        assertEquals(registrationDate, registration.getRegistrationDate());

        Optional<Registration> isRegister = registrationRepository
                .findByPatientIdAndHospitalId(patient.getId(), hospital.getId());
        assertTrue(isRegister.isPresent(), "Repository should contain new registration");
    }

    @Test
    @DisplayName("List all patients of a hospital")
    void getPatientsByHospitalIdTest() {

        Patient  p1 = new Patient();
        p1.setFirstName("Max1");
        p1.setLastName("Mustermann1");
        patientRepository.save(p1);

        Patient  p2 = new Patient();
        p2.setFirstName("Max2");
        p2.setLastName("Mustermann2");
        patientRepository.save(p2);

        Hospital h = new Hospital();
        h.setName("Klinikum Großhaden");
        h.setCapacity(100);
        hospitalRepository.save(h);

        registrationService.registerPatientInHospital(p1.getId(), h.getId(), LocalDate.now());
        registrationService.registerPatientInHospital(p2.getId(), h.getId(), LocalDate.now());

        List<Patient> patients = registrationService.getPatientsByHospitalId(h.getId());

        assertEquals(2, patients.size(), "Should return both registered patients");
        assertTrue(patients.stream().anyMatch(p -> p.getId().equals(p1.getId())));
        assertTrue(patients.stream().anyMatch(p -> p.getId().equals(p2.getId())));
    }

    @Test
    @DisplayName("List all hospitals in which a patient has been registered")
    void getHospitalsByPatientIdTest() {

        Patient p = new Patient();
        p.setFirstName("Max");
        p.setLastName("Mustermann");
        patientRepository.save(p);

        Hospital h1 = new Hospital();
        h1.setName("Klinikum Großhaden");
        h1.setCapacity(30);
        hospitalRepository.save(h1);

        Hospital h2 = new Hospital();
        h2.setName("TUM Klinikum");
        h2.setCapacity(40);
        hospitalRepository.save(h2);

        registrationService.registerPatientInHospital(p.getId(), h1.getId(), LocalDate.now());
        registrationService.registerPatientInHospital(p.getId(), h2.getId(), LocalDate.now());

        List<Hospital> hospitals = registrationService.getHospitalsByPatientId(p.getId());

        assertEquals(2, hospitals.size(), "Should return both hospitals");
        assertTrue(hospitals.stream().anyMatch(h -> h.getId().equals(h1.getId())));
        assertTrue(hospitals.stream().anyMatch(h -> h.getId().equals(h2.getId())));
    }

    @Test
    @DisplayName("Attempting to register with a non-existent patient or hospital, throws Exception")
    void registerPatientInHospitalExceptionTest() {
        assertThrows(EntityNotFoundException.class, () ->
                registrationService.registerPatientInHospital(1L, 999L, LocalDate.now())
        );
        assertThrows(EntityNotFoundException.class, () ->
                registrationService.registerPatientInHospital(999L, 1L, LocalDate.now())
        );
    }

    @Test
    @DisplayName("Duplicate registration throws IllegalStateException")
    void registerPatientInHospitalDuplicateTest() {
        // Arrange
        Patient  p = new Patient();
        p.setFirstName("Max");
        p.setLastName("Mustermann");
        patientRepository.save(p);

        Hospital h = new Hospital();
        h.setName("Klinikum Großhaden");
        hospitalRepository.save(h);

        registrationService.registerPatientInHospital(p.getId(), h.getId(), LocalDate.now());

        assertThrows(IllegalStateException.class, () ->
                registrationService.registerPatientInHospital(p.getId(), h.getId(), LocalDate.now())
        );
    }
}