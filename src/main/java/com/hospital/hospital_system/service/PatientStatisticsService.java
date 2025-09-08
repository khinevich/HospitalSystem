package com.hospital.hospital_system.service;

import com.hospital.hospital_system.model.PatientAgeStats;
import com.hospital.hospital_system.repository.PatientAgeStatsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class PatientStatisticsService {

    private static final Long LARGEST_HOSPITAL_ID = 1L; // Replace with actual ID

    @Autowired
    private PatientAgeStatsRepository statRepository;

    // Cache the statistics in memory for even faster access
    private Map<String, List<PatientAgeStats>> statsByGender = new ConcurrentHashMap<>();
    private List<PatientAgeStats> allStats = new ArrayList<>();

    public void loadStatistics() {
        try {
            // Load all statistics for the largest hospital
            List<PatientAgeStats> stats = statRepository.findByHospitalIdOrderByYearAscMonthAsc(LARGEST_HOSPITAL_ID);

            // Group by gender
            Map<String, List<PatientAgeStats>> grouped = stats.stream()
                    .collect(Collectors.groupingBy(PatientAgeStats::getSex));

            // Update cache
            this.statsByGender = grouped;
            this.allStats = stats;
        } catch (Exception e) {
            System.err.println("Error loading statistics: " + e.getMessage());
            this.statsByGender = new ConcurrentHashMap<>();
            this.allStats = new ArrayList<>();
        }
    }

    public List<PatientAgeStats> getStatisticsBySex(String sex) {
        if (allStats.isEmpty()) {
            loadStatistics();
        }
        return statsByGender.getOrDefault(sex, Collections.emptyList());
    }

    public List<PatientAgeStats> getAllStatistics() {
        if (allStats.isEmpty()) {
            loadStatistics();
        }
        return allStats;
    }
}
