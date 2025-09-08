package com.hospital.hospital_system.service;

import com.hospital.hospital_system.model.Hospital;
import com.hospital.hospital_system.repository.HospitalRepository;
import com.hospital.hospital_system.repository.PatientAgeStatsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Component
@EnableScheduling
public class PatientStatisticsCalculator {

    private static final Long LARGEST_HOSPITAL_ID = 1L; // Replace with actual ID

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PatientAgeStatsRepository statRepository;

    @Autowired
    private HospitalRepository hospitalRepository;

    @Transactional
    public void calculateStatistics() {
        try {
            Optional<Hospital> hospital = hospitalRepository.findById(LARGEST_HOSPITAL_ID);
            if (hospital.isEmpty()) {
                return;
            }
            statRepository.deleteByHospitalId(LARGEST_HOSPITAL_ID);
            jdbcTemplate.update(
                    "INSERT INTO patient_age_stats (year_of, month_of_year, sex, avg_age, patient_count, hospital_id) " +
                            "SELECT " +
                            "   EXTRACT(YEAR FROM r.registration_date)  AS year_of, " +
                            "   EXTRACT(MONTH FROM r.registration_date) AS month_of_year, " +
                            "   p.gender                               AS sex, " +
                            "   AVG(DATEDIFF('DAY', p.date_of_birth, r.registration_date) / 365.25) AS avg_age, " +
                            "   COUNT(*)                               AS patient_count, " +
                            "   r.hospital_id " +
                            "FROM registrations r " +
                            "JOIN patients p ON p.id = r.patient_id " +
                            "WHERE r.registration_date >= ? AND r.hospital_id = ? " +
                            "GROUP BY " +
                            "   EXTRACT(YEAR FROM r.registration_date), " +
                            "   EXTRACT(MONTH FROM r.registration_date), " +
                            "   p.gender, " +
                            "   r.hospital_id",
                    LocalDate.now().minusYears(10),
                    LARGEST_HOSPITAL_ID);
        } catch (Exception e) {
            System.err.println("Error calculating statistics: " + e.getMessage());
        }
    }
}
