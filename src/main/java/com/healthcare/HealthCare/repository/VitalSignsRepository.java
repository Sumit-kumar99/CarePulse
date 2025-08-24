package com.healthcare.HealthCare.repository;

import com.healthcare.HealthCare.model.VitalSigns;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VitalSignsRepository extends JpaRepository<VitalSigns, Long> {

    @Query("SELECT v FROM VitalSigns v WHERE v.patient.patientId = ?1 ORDER BY v.timestamp DESC")
    List<VitalSigns> findByPatientIdOrderByTimestampDesc(String patientId);

    @Query("SELECT v FROM VitalSigns v WHERE v.patient.patientId = ?1 AND v.timestamp >= ?2 ORDER BY v.timestamp DESC")
    List<VitalSigns> findByPatientIdAndTimestampAfter(String patientId, LocalDateTime after);

    @Query("SELECT v FROM VitalSigns v WHERE v.patient.id = ?1 ORDER BY v.timestamp DESC LIMIT 1")
    VitalSigns findLatestByPatientId(Long patientId);
}