package com.cnole.patientclinicals.clinicalsapi.repos;

import com.cnole.patientclinicals.clinicalsapi.models.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
}