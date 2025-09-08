package com.hospital.hospital_system.repository;

import com.hospital.hospital_system.model.Hospital;
import com.hospital.hospital_system.model.Patient;
import com.hospital.hospital_system.model.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    Optional<Registration> findByPatientIdAndHospitalId(Long patientId, Long hospitalId);

    List<Registration> findByHospitalId(Long hospitalId);

    @Query("SELECT r.hospital FROM Registration r WHERE r.patient.id = :patientId")
    List<Hospital> findHospitalsByPatientId(@Param("patientId") Long patientId);

    @Query("SELECT r.patient FROM Registration r WHERE r.hospital.id = :hospitalId")
    List<Patient> findPatientsByHospitalId(@Param("hospitalId") Long hospitalId);

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("DELETE FROM Registration r WHERE r.hospital.id = :hospitalId")
    void deleteAllByHospitalId(@Param("hospitalId") Long hospitalId);
}
