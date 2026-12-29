package com.cnole.patientclinicals.clinicalsapi.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cnole.patientclinicals.clinicalsapi.models.Patient;
import com.cnole.patientclinicals.clinicalsapi.repos.PatientRepository;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class PatientControllerTest {

    private PatientRepository patientRepository;
    private PatientController patientController;

    @BeforeEach
    void setUp() throws Exception {
        patientRepository = mock(PatientRepository.class);
        patientController = new PatientController();
        injectRepository(patientController, "patientRepository", patientRepository);
    }

    @Test
    void createPatient_returnsCreatedResponseAndSavedPatient() {
        Patient patientToSave = createPatient(1L, "Alice", "Johnson", 25);
        Patient savedPatient = createPatient(1L, "Alice", "Johnson", 25);

        when(patientRepository.save(patientToSave)).thenReturn(savedPatient);

        ResponseEntity<Patient> response = patientController.createPatient(patientToSave);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(savedPatient, response.getBody());
        verify(patientRepository).save(patientToSave);
    }

    @Test
    void getAllPatients_returnsAllPatientsFromRepository() {
        Patient firstPatient = createPatient(1L, "Alice", "Johnson", 25);
        Patient secondPatient = createPatient(2L, "Bob", "Smith", 30);
        List<Patient> expectedPatients = Arrays.asList(firstPatient, secondPatient);

        when(patientRepository.findAll()).thenReturn(expectedPatients);

        List<Patient> actualPatients = patientController.getAllPatients();

        assertEquals(2, actualPatients.size());
        assertEquals(expectedPatients, actualPatients);
        verify(patientRepository).findAll();
    }

    @Test
    void getPatientById_whenPatientExists_returnsOkResponseWithPatient() {
        Patient patient = createPatient(1L, "Alice", "Johnson", 25);

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));

        ResponseEntity<Patient> response = patientController.getPatientById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(patient, response.getBody());
        verify(patientRepository).findById(1L);
    }

    @Test
    void getPatientById_whenPatientDoesNotExist_returnsNotFoundResponse() {
        when(patientRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseEntity<Patient> response = patientController.getPatientById(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
        verify(patientRepository).findById(99L);
    }

    @Test
    void updatePatient_whenPatientExists_returnsUpdatedPatient() {
        Patient existingPatient = createPatient(1L, "Alice", "Johnson", 25);
        Patient updatedDetails = createPatient(null, "Alicia", "Brown", 26);

        when(patientRepository.findById(1L)).thenReturn(Optional.of(existingPatient));
        when(patientRepository.save(any(Patient.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<Patient> response = patientController.updatePatient(1L, updatedDetails);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Alicia", response.getBody().getFirstName());
        assertEquals("Brown", response.getBody().getLastName());
        assertEquals(26, response.getBody().getAge());
        verify(patientRepository).findById(1L);
        verify(patientRepository).save(existingPatient);
    }

    @Test
    void updatePatient_whenPatientDoesNotExist_returnsNotFoundResponse() {
        Patient updatedDetails = createPatient(null, "Alicia", "Brown", 26);

        when(patientRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseEntity<Patient> response = patientController.updatePatient(99L, updatedDetails);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
        verify(patientRepository).findById(99L);
        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    void deletePatient_whenPatientExists_returnsNoContentResponse() {
        when(patientRepository.existsById(1L)).thenReturn(true);

        ResponseEntity<Void> response = patientController.deletePatient(1L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(patientRepository).existsById(1L);
        verify(patientRepository).deleteById(1L);
    }

    @Test
    void deletePatient_whenPatientDoesNotExist_returnsNotFoundResponse() {
        when(patientRepository.existsById(99L)).thenReturn(false);

        ResponseEntity<Void> response = patientController.deletePatient(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
        verify(patientRepository).existsById(99L);
        verify(patientRepository, never()).deleteById(anyLong());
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