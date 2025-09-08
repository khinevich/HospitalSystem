package com.hospital.hospital_system.repository;

import com.hospital.hospital_system.model.PatientAgeStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface PatientAgeStatsRepository extends JpaRepository<PatientAgeStats, Long> {
    List<PatientAgeStats> findByHospitalIdOrderByYearAscMonthAsc(Long hospitalId);

    @Modifying
    @Transactional
    @Query("DELETE FROM PatientAgeStats p WHERE p.hospital.id = :hospitalId")
    void deleteByHospitalId(@Param("hospitalId") Long hospitalId);
}
