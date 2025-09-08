package com.hospital.hospital_system.IntegrationTests;

import com.hospital.hospital_system.config.TestConfig;
import com.hospital.hospital_system.model.Hospital;
import com.hospital.hospital_system.model.Patient;
import com.hospital.hospital_system.model.PatientAgeStats;
import com.hospital.hospital_system.service.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {"spring.profiles.active=test"})
@Import(TestConfig.class)
@Transactional
class PatientStatisticsServiceIntegrationTest {

    @Autowired
    private HospitalService hospitalService;

    @Autowired
    private PatientService patientService;

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private PatientStatisticsCalculator statisticsCalculator;

    @Autowired
    private PatientStatisticsService statisticsService;

    @Test
    @DisplayName("Pre-aggregated stats reflect unique registered visits without duplicate registration errors")
    void testPreAggregatedStatistics_NoDuplicates() {
        Hospital hospital = new Hospital();
        hospital.setName("Demo Hospital");
        hospital.setAddress("123 Main St");
        hospital.setCapacity(500);
        hospital = hospitalService.createHospital(hospital);

        Patient aliceMay = new Patient();
        aliceMay.setFirstName("Alice");
        aliceMay.setLastName("Smith");
        aliceMay.setDateOfBirth(LocalDate.of(2000, 1, 1));
        aliceMay.setGender("F");
        aliceMay = patientService.createPatient(aliceMay);

        Patient aliceJun = new Patient();
        aliceJun.setFirstName("Alicia");
        aliceJun.setLastName("Jones");
        aliceJun.setDateOfBirth(LocalDate.of(2000, 1, 1));
        aliceJun.setGender("F");
        aliceJun = patientService.createPatient(aliceJun);

        Patient bob = new Patient();
        bob.setFirstName("Bob");
        bob.setLastName("Brown");
        bob.setDateOfBirth(LocalDate.of(1990, 6, 15));
        bob.setGender("M");
        bob = patientService.createPatient(bob);

        LocalDate mayDate = LocalDate.of(2025, 5, 10);
        LocalDate junDate = LocalDate.of(2025, 6, 20);
        registrationService.registerPatientInHospital(aliceMay.getId(), hospital.getId(), mayDate);
        registrationService.registerPatientInHospital(aliceJun.getId(), hospital.getId(), junDate);
        registrationService.registerPatientInHospital(bob.getId(), hospital.getId(), mayDate);

        // Calculate and load statistics
        statisticsCalculator.calculateStatistics();
        statisticsService.loadStatistics();

        // Retrieve and verify stats
        List<PatientAgeStats> stats = statisticsService.getAllStatistics();
        assertEquals(3, stats.size(), "Should have three month/sex entries");

        // Compute expected ages
        double expectedAgeAliceMay = ChronoUnit.DAYS.between(aliceMay.getDateOfBirth(), mayDate) / 365.25;
        double expectedAgeAliceJun = ChronoUnit.DAYS.between(aliceJun.getDateOfBirth(), junDate) / 365.25;
        double expectedAgeBob = ChronoUnit.DAYS.between(bob.getDateOfBirth(), mayDate) / 365.25;

        // May/F
        PatientAgeStats mayF = stats.stream()
                .filter(s -> s.getYear() == 2025 && s.getMonth() == 5 && "F".equals(s.getSex()))
                .findFirst().orElseThrow();
        assertEquals(1, mayF.getPatientCount());
        assertEquals(expectedAgeAliceMay, mayF.getAvgAge(), 1e-3);

        // May/M
        PatientAgeStats mayM = stats.stream()
                .filter(s -> s.getYear() == 2025 && s.getMonth() == 5 && "M".equals(s.getSex()))
                .findFirst().orElseThrow();
        assertEquals(1, mayM.getPatientCount());
        assertEquals(expectedAgeBob, mayM.getAvgAge(), 1e-3);

        // Jun/F
        PatientAgeStats junF = stats.stream()
                .filter(s -> s.getYear() == 2025 && s.getMonth() == 6 && "F".equals(s.getSex()))
                .findFirst().orElseThrow();
        assertEquals(1, junF.getPatientCount());
        assertEquals(expectedAgeAliceJun, junF.getAvgAge(), 1e-3);

        // Verify filter by sex
        assertEquals(2, statisticsService.getStatisticsBySex("F").size());
    }
}
