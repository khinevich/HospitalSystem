package com.hospital.hospital_system.IntegrationTests;

import com.hospital.hospital_system.config.TestConfig;
import com.hospital.hospital_system.model.Patient;
import com.hospital.hospital_system.repository.PatientRepository;
import com.hospital.hospital_system.service.PatientService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {"spring.profiles.active=test"})
@Import(TestConfig.class)
@Transactional
class PatientServiceIntegrationTest {

    @Autowired
    private PatientService patientService;
    @Autowired
    private PatientRepository patientRepository;

    @Test
    @DisplayName("Create a new Patient")
    void createPatientTest() {

        Patient newPatient = new Patient();
        newPatient.setFirstName("Max");
        newPatient.setLastName("Mustermann");
        newPatient.setDateOfBirth(LocalDate.of(1990, 1, 1));
        newPatient.setGender("Male");
        newPatient.setPhoneNumber("123-456-7890");
        newPatient.setEmail("max.mustermann@gmail.com");
        newPatient.setAddress("123 Max St");

        patientService.createPatient(newPatient);

        assertNotNull(newPatient.getId(), "New Patient should have generated ID");
        Optional<Patient> isPatient = patientRepository.findById(newPatient.getId());
        assertTrue(isPatient.isPresent(), "Patient should be present in repository");

        Patient patient = isPatient.get();
        assertEquals("Max", patient.getFirstName());
        assertEquals("Mustermann", patient.getLastName());
        assertEquals(LocalDate.of(1990, 1, 1), patient.getDateOfBirth());
        assertEquals("123-456-7890", patient.getPhoneNumber());
        assertEquals("max.mustermann@gmail.com", patient.getEmail());
        assertEquals("123 Max St", patient.getAddress());
    }

    @Test
    @DisplayName("Update an existing Patient’s phone and email")
    void updatePatientTest() {

        Patient newPatient = new Patient();
        newPatient.setFirstName("Max");
        newPatient.setLastName("Mustermann");
        newPatient.setDateOfBirth(LocalDate.of(1990, 1, 1));
        newPatient.setGender("Male");
        newPatient.setPhoneNumber("123-456-7890");
        newPatient.setEmail("max.mustermann@gmail.com");
        newPatient.setAddress("123 Max St");

        patientService.createPatient(newPatient);

        Patient updatedPatient = new Patient();
        updatedPatient.setId(newPatient.getId());
        updatedPatient.setFirstName(newPatient.getFirstName());
        updatedPatient.setLastName(newPatient.getLastName());
        updatedPatient.setDateOfBirth(newPatient.getDateOfBirth());
        updatedPatient.setGender(newPatient.getGender());
        updatedPatient.setPhoneNumber("999-9999");
        updatedPatient.setEmail("new@example.com");
        updatedPatient.setAddress(newPatient.getAddress());

        patientService.updatePatient(updatedPatient);

        assertEquals(newPatient.getId(), updatedPatient.getId());
        Optional<Patient> isPatient = patientRepository.findById(newPatient.getId());
        assertTrue(isPatient.isPresent(), "Patient should still exist after update");

        Patient patient = isPatient.get();
        assertEquals("999-9999", patient.getPhoneNumber());
        assertEquals("new@example.com",patient.getEmail());
    }

    @Test
    @DisplayName("Delete Patient")
    void deletePatientTest() {

        Patient newPatient = new Patient();
        newPatient.setFirstName("Max");
        newPatient.setLastName("Mustermann");
        newPatient.setDateOfBirth(LocalDate.of(1990, 1, 1));
        newPatient.setGender("Male");
        newPatient.setPhoneNumber("123-456-7890");
        newPatient.setEmail("max.mustermann@gmail.com");
        newPatient.setAddress("123 Max St");
        patientService.createPatient(newPatient);

        patientService.deletePatientById(newPatient.getId());

        Optional<Patient> isPatient = patientRepository.findById(newPatient.getId());
        assertFalse(isPatient.isPresent(), "Patient should have been deleted");
        assertThrows(EntityNotFoundException.class, () ->
                patientService.getPatientById(newPatient.getId()), "getPatientById should throw EntityNotFoundException after deletion");
    }
}