package com.cnole.patientclinicals.clinicalsapi.controllers;

import com.cnole.patientclinicals.clinicalsapi.dto.ClinicalDataRequest;
import com.cnole.patientclinicals.clinicalsapi.models.ClinicalData;
import com.cnole.patientclinicals.clinicalsapi.models.Patient;
import com.cnole.patientclinicals.clinicalsapi.repos.ClinicalDataRepository;
import com.cnole.patientclinicals.clinicalsapi.repos.PatientRepository;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/clinicaldata")
@CrossOrigin(origins = "http://localhost:3000")
public class ClinicalDataController {

    private static final Logger logger = LoggerFactory.getLogger(ClinicalDataController.class);

    @Autowired
    private ClinicalDataRepository clinicalDataRepository;

    @Autowired
    private PatientRepository patientRepository;

    @PostMapping
    public ResponseEntity<ClinicalData> createClinicalData(@RequestBody ClinicalData clinicalData) {
        logger.info("Creating new clinical data: {}", clinicalData);
        ClinicalData savedClinicalData = clinicalDataRepository.save(clinicalData);
        return new ResponseEntity<>(savedClinicalData, HttpStatus.CREATED);
    }

    @GetMapping
    public List<ClinicalData> getAllClinicalData() {
        logger.info("Fetching all clinical data");
        return clinicalDataRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClinicalData> getClinicalDataById(@PathVariable Long id) {
        logger.info("Fetching clinical data with id: {}", id);
        Optional<ClinicalData> clinicalData = clinicalDataRepository.findById(id);
        return clinicalData.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClinicalData> updateClinicalData(@PathVariable Long id,
                                                            @RequestBody ClinicalData clinicalDataDetails) {
        logger.info("Updating clinical data with id: {}", id);
        Optional<ClinicalData> optionalClinicalData = clinicalDataRepository.findById(id);

        if (optionalClinicalData.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        ClinicalData clinicalData = optionalClinicalData.get();
        clinicalData.setComponentName(clinicalDataDetails.getComponentName());
        clinicalData.setComponentValue(clinicalDataDetails.getComponentValue());
        clinicalData.setMeasuredDateTime(clinicalDataDetails.getMeasuredDateTime());

        ClinicalData updatedClinicalData = clinicalDataRepository.save(clinicalData);
        return ResponseEntity.ok(updatedClinicalData);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClinicalData(@PathVariable Long id) {
        logger.info("Deleting clinical data with id: {}", id);
        if (!clinicalDataRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        clinicalDataRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    //method that receives patient id, clinical data and save it to the database
    @PostMapping("/clinicals")
    public ResponseEntity<ClinicalData> createClinicalDataForPatient(@RequestBody ClinicalDataRequest request) {
        logger.info("Creating clinical data for patient with id: {}", request.getPatientId());
        
        ClinicalData clinicalData = new ClinicalData();
        clinicalData.setComponentName(request.getComponentName());
        clinicalData.setComponentValue(request.getComponentValue());

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new RuntimeException("Patient not found with id: " + request.getPatientId()));
        clinicalData.setPatient(patient);

        ClinicalData savedClinicalData = clinicalDataRepository.save(clinicalData);
        return new ResponseEntity<>(savedClinicalData, HttpStatus.CREATED);
    }
}