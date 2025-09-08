package com.hospital.hospital_system.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "Patient_Age_Stats")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientAgeStats {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "year_of", nullable = false)
    private Integer year;

    @Column(name = "month_of_year", nullable = false)
    private Integer month;

    @Column(nullable = false)
    private String sex;

    @Column(name = "avg_age", nullable = false)
    private Double avgAge;

    @Column(name = "patient_count", nullable = false)
    private Integer patientCount;

    @ManyToOne
    @JoinColumn(name = "hospital_id", nullable = false)
    private Hospital hospital;
}
