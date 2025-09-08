package com.hospital.hospital_system.IntegrationTests;

import com.hospital.hospital_system.config.TestConfig;
import com.hospital.hospital_system.model.Hospital;
import com.hospital.hospital_system.model.Patient;
import com.hospital.hospital_system.repository.HospitalRepository;
import com.hospital.hospital_system.repository.PatientRepository;
import com.hospital.hospital_system.repository.RegistrationRepository;
import com.hospital.hospital_system.service.HospitalService;
import com.hospital.hospital_system.service.RegistrationService;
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
class HospitalServiceIntegrationTest {

    @Autowired
    private HospitalRepository hospitalRepository;
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private RegistrationRepository registrationRepository;

    @Autowired
    private RegistrationService registrationService;
    @Autowired
    private HospitalService hospitalService;

    @Test
    @DisplayName("Create a new Hospital Test")
    void createHospitalTest() {
        Hospital newHospital = new Hospital();
        newHospital.setName("Test Hospital");
        newHospital.setAddress("100 Test St");
        newHospital.setPhoneNumber("123-456-7890");
        newHospital.setEmail("test@testhospital.com");
        newHospital.setCapacity(150);

        hospitalService.createHospital(newHospital);

        assertNotNull(newHospital.getId(), "Saved Hospital has an ID");
        Optional<Hospital> savedHospital = hospitalRepository.findById(newHospital.getId());
        assertTrue(savedHospital.isPresent(), "Hospital is present in repository");

        Hospital testHospital = savedHospital.get();
        assertEquals("Test Hospital", testHospital.getName());
        assertEquals("100 Test St", testHospital.getAddress());
        assertEquals("123-456-7890", testHospital.getPhoneNumber());
        assertEquals("test@testhospital.com", testHospital.getEmail());
        assertEquals(150, testHospital.getCapacity());
    }

    @Test
    @DisplayName("Update an existing Hospital’s details")
    void updateHospitalTest() {
        Hospital newHospital = new Hospital();
        newHospital.setName("Test Hospital");
        newHospital.setAddress("100 Test St");
        newHospital.setPhoneNumber("123-456-7890");
        newHospital.setEmail("test@testhospital.com");
        newHospital.setCapacity(150);

        hospitalRepository.save(newHospital);

        Hospital updatedHospital = new Hospital();
        updatedHospital.setId(newHospital.getId());
        updatedHospital.setName("Hospital Test");
        updatedHospital.setAddress("001 St Test");
        updatedHospital.setPhoneNumber("098-765-4321");

        hospitalService.updateHospital(updatedHospital);

        assertEquals(newHospital.getId(), updatedHospital.getId());
        Optional<Hospital> testHospital = hospitalRepository.findById(newHospital.getId());
        assertTrue(testHospital.isPresent(), "Hospital still exists after update");

        Hospital testHospitalObj = testHospital.get();
        assertEquals("Hospital Test", testHospitalObj.getName());
        assertEquals("001 St Test", testHospitalObj.getAddress());
        assertEquals("098-765-4321", testHospitalObj.getPhoneNumber());


    }

    @Test
    @DisplayName("Delete Hospital")
    void deleteHospitalTest() {
        Hospital hospital = new Hospital();
        hospital.setName("Test Hospital");
        hospital.setAddress("100 Test St");
        hospital.setPhoneNumber("123-456-7890");
        hospital.setEmail("test@testhospital.com");
        hospital.setCapacity(150);
        hospitalRepository.save(hospital);

        hospitalService.deleteHospital(hospital.getId());

        Optional<Hospital> deletedHospital = hospitalRepository.findById(hospital.getId());

        assertFalse(deletedHospital.isPresent(), "Hospital should have been deleted");
        assertFalse(hospitalService.getHospitalById(hospital.getId()).isPresent(),
                "getHospitalById should be empty after deletion");
    }

    @Test
    @DisplayName("Deleting a hospital should not delete its patients")
    void deleteHospitalKeepPatientsTest() {
        Patient patient = new Patient();
        patient.setFirstName("Test");
        patient.setLastName("Patient");
        patientRepository.save(patient);

        Hospital hospital = new Hospital();
        hospital.setName("Test Hospital");
        hospital.setAddress("100 Test St");
        hospital.setPhoneNumber("123-456-7890");
        hospital.setEmail("test@testhospital.com");
        hospital.setCapacity(150);
        hospitalRepository.save(hospital);

        registrationService.registerPatientInHospital(
                patient.getId(),
                hospital.getId(),
                LocalDate.now()
        );

        hospitalService.deleteHospital(hospital.getId());

        Optional<Patient> maybePatient = patientRepository.findById(patient.getId());
        assertTrue(maybePatient.isPresent(),
                "Patient should not be deleted when hospital is deleted");

        assertTrue(registrationRepository.findByHospitalId(hospital.getId()).isEmpty(),
                "Registrations for the deleted hospital should be removed"
        );
    }
}