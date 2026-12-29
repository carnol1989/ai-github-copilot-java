package com.cnole.patientclinicals.clinicalsapi.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cnole.patientclinicals.clinicalsapi.dto.ClinicalDataRequest;
import com.cnole.patientclinicals.clinicalsapi.models.ClinicalData;
import com.cnole.patientclinicals.clinicalsapi.models.Patient;
import com.cnole.patientclinicals.clinicalsapi.repos.ClinicalDataRepository;
import com.cnole.patientclinicals.clinicalsapi.repos.PatientRepository;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class ClinicalDataControllerTest {

    private ClinicalDataRepository clinicalDataRepository;
    private PatientRepository patientRepository;
    private ClinicalDataController clinicalDataController;

    @BeforeEach
    void setUp() throws Exception {
        clinicalDataRepository = mock(ClinicalDataRepository.class);
        patientRepository = mock(PatientRepository.class);
        clinicalDataController = new ClinicalDataController();

        injectRepository(clinicalDataController, "clinicalDataRepository", clinicalDataRepository);
        injectRepository(clinicalDataController, "patientRepository", patientRepository);
    }

    @Test
    void createClinicalData_returnsCreatedResponseAndSavedClinicalData() {
        ClinicalData clinicalDataToSave = createClinicalData(1L, "Glucose", "100", LocalDateTime.of(2024, 1, 1, 10, 0), null);
        ClinicalData savedClinicalData = createClinicalData(1L, "Glucose", "100", LocalDateTime.of(2024, 1, 1, 10, 0), null);

        when(clinicalDataRepository.save(clinicalDataToSave)).thenReturn(savedClinicalData);

        ResponseEntity<ClinicalData> response = clinicalDataController.createClinicalData(clinicalDataToSave);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(savedClinicalData, response.getBody());
        verify(clinicalDataRepository).save(clinicalDataToSave);
    }

    @Test
    void getAllClinicalData_returnsAllClinicalDataFromRepository() {
        ClinicalData firstData = createClinicalData(1L, "Glucose", "100", LocalDateTime.of(2024, 1, 1, 10, 0), null);
        ClinicalData secondData = createClinicalData(2L, "Blood Pressure", "120/80", LocalDateTime.of(2024, 1, 1, 11, 0), null);
        List<ClinicalData> expectedClinicalData = Arrays.asList(firstData, secondData);

        when(clinicalDataRepository.findAll()).thenReturn(expectedClinicalData);

        List<ClinicalData> actualClinicalData = clinicalDataController.getAllClinicalData();

        assertEquals(2, actualClinicalData.size());
        assertEquals(expectedClinicalData, actualClinicalData);
        verify(clinicalDataRepository).findAll();
    }

    @Test
    void getClinicalDataById_whenClinicalDataExists_returnsOkResponseWithClinicalData() {
        ClinicalData clinicalData = createClinicalData(1L, "Glucose", "100", LocalDateTime.of(2024, 1, 1, 10, 0), null);

        when(clinicalDataRepository.findById(1L)).thenReturn(Optional.of(clinicalData));

        ResponseEntity<ClinicalData> response = clinicalDataController.getClinicalDataById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(clinicalData, response.getBody());
        verify(clinicalDataRepository).findById(1L);
    }

    @Test
    void getClinicalDataById_whenClinicalDataDoesNotExist_returnsNotFoundResponse() {
        when(clinicalDataRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseEntity<ClinicalData> response = clinicalDataController.getClinicalDataById(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
        verify(clinicalDataRepository).findById(99L);
    }

    @Test
    void updateClinicalData_whenClinicalDataExists_returnsUpdatedClinicalData() {
        ClinicalData existingClinicalData = createClinicalData(1L, "Glucose", "100", LocalDateTime.of(2024, 1, 1, 10, 0), null);
        ClinicalData updatedDetails = createClinicalData(null, "Hemoglobin", "12", LocalDateTime.of(2024, 1, 2, 9, 30), null);

        when(clinicalDataRepository.findById(1L)).thenReturn(Optional.of(existingClinicalData));
        when(clinicalDataRepository.save(any(ClinicalData.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<ClinicalData> response = clinicalDataController.updateClinicalData(1L, updatedDetails);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Hemoglobin", response.getBody().getComponentName());
        assertEquals("12", response.getBody().getComponentValue());
        assertEquals(LocalDateTime.of(2024, 1, 2, 9, 30), response.getBody().getMeasuredDateTime());
        verify(clinicalDataRepository).findById(1L);
        verify(clinicalDataRepository).save(existingClinicalData);
    }

    @Test
    void updateClinicalData_whenClinicalDataDoesNotExist_returnsNotFoundResponse() {
        ClinicalData updatedDetails = createClinicalData(null, "Hemoglobin", "12", LocalDateTime.of(2024, 1, 2, 9, 30), null);

        when(clinicalDataRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseEntity<ClinicalData> response = clinicalDataController.updateClinicalData(99L, updatedDetails);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
        verify(clinicalDataRepository).findById(99L);
        verify(clinicalDataRepository, never()).save(any(ClinicalData.class));
    }

    @Test
    void deleteClinicalData_whenClinicalDataExists_returnsNoContentResponse() {
        when(clinicalDataRepository.existsById(1L)).thenReturn(true);

        ResponseEntity<Void> response = clinicalDataController.deleteClinicalData(1L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(clinicalDataRepository).existsById(1L);
        verify(clinicalDataRepository).deleteById(1L);
    }

    @Test
    void deleteClinicalData_whenClinicalDataDoesNotExist_returnsNotFoundResponse() {
        when(clinicalDataRepository.existsById(99L)).thenReturn(false);

        ResponseEntity<Void> response = clinicalDataController.deleteClinicalData(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
        verify(clinicalDataRepository).existsById(99L);
        verify(clinicalDataRepository, never()).deleteById(anyLong());
    }

    @Test
    void createClinicalDataForPatient_whenPatientExists_returnsCreatedResponseAndSavesWithPatient() {
        Patient patient = createPatient(1L, "Alice", "Johnson", 25);
        ClinicalDataRequest request = createClinicalDataRequest(1L, "Hemoglobin", "12");

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(clinicalDataRepository.save(any(ClinicalData.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<ClinicalData> response = clinicalDataController.createClinicalDataForPatient(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Hemoglobin", response.getBody().getComponentName());
        assertEquals("12", response.getBody().getComponentValue());
        assertEquals(patient, response.getBody().getPatient());
        verify(patientRepository).findById(1L);
        verify(clinicalDataRepository).save(any(ClinicalData.class));
    }

    @Test
    void createClinicalDataForPatient_whenPatientDoesNotExist_throwsRuntimeException() {
        ClinicalDataRequest request = createClinicalDataRequest(99L, "Hemoglobin", "12");

        when(patientRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> clinicalDataController.createClinicalDataForPatient(request));

        assertEquals("Patient not found with id: 99", exception.getMessage());
        verify(patientRepository).findById(99L);
        verify(clinicalDataRepository, never()).save(any(ClinicalData.class));
    }

    private ClinicalData createClinicalData(Long id, String componentName, String componentValue,
                                            LocalDateTime measuredDateTime, Patient patient) {
        ClinicalData clinicalData = new ClinicalData();
        clinicalData.setId(id);
        clinicalData.setComponentName(componentName);
        clinicalData.setComponentValue(componentValue);
        clinicalData.setMeasuredDateTime(measuredDateTime);
        clinicalData.setPatient(patient);
        return clinicalData;
    }

    private ClinicalDataRequest createClinicalDataRequest(Long patientId, String componentName, String componentValue) {
        ClinicalDataRequest request = new ClinicalDataRequest();
        request.setPatientId(patientId);
        request.setComponentName(componentName);
        request.setComponentValue(componentValue);
        return request;
    }

    private Patient createPatient(Long id, String firstName, String lastName, int age) {
        Patient patient = new Patient();
        patient.setId(id);
        patient.setFirstName(firstName);
        patient.setLastName(lastName);
        patient.setAge(age);
        return patient;
    }

    private void injectRepository(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}