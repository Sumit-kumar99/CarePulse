package com.healthcare.HealthCare.service;

import com.healthcare.HealthCare.model.Patient;

import com.healthcare.HealthCare.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class PatientService {

    @Autowired
    private PatientRepository patientRepository;

    public Patient savePatient(Patient patient) {
        return patientRepository.save(patient);
    }

    public Optional<Patient> getPatientById(Long id) {
        return patientRepository.findById(id);
    }

    public Optional<Patient> getPatientByPatientId(String patientId) {
        return patientRepository.findByPatientId(patientId);
    }

    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    public List<Patient> getPatientsByRoom(String roomNumber) {
        return patientRepository.findByRoomNumber(roomNumber);
    }

    public List<Patient> getPatientsByDoctor(String doctorName) {
        return patientRepository.findByDoctorAssigned(doctorName);
    }

    public void deletePatient(Long id) {
        patientRepository.deleteById(id);
    }
}