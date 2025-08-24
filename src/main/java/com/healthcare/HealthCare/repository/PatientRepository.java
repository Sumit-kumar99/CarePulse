package com.healthcare.HealthCare.repository;

import com.healthcare.HealthCare.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByPatientId(String patientId);

    @Query("SELECT p FROM Patient p WHERE p.roomNumber = ?1")
    List<Patient> findByRoomNumber(String roomNumber);

    @Query("SELECT p FROM Patient p WHERE p.doctorAssigned = ?1")
    List<Patient> findByDoctorAssigned(String doctorName);
}