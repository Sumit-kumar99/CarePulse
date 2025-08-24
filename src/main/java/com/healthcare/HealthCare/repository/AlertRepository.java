package com.healthcare.HealthCare.repository;

import com.healthcare.HealthCare.model.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {

    @Query("SELECT a FROM Alert a WHERE a.acknowledged = false ORDER BY a.timestamp DESC")
    List<Alert> findUnacknowledgedAlerts();

    @Query("SELECT a FROM Alert a WHERE a.patient.patientId = ?1 ORDER BY a.timestamp DESC")
    List<Alert> findByPatientIdOrderByTimestampDesc(String patientId);

    @Query("SELECT a FROM Alert a WHERE a.severity = ?1 AND a.acknowledged = false ORDER BY a.timestamp DESC")
    List<Alert> findBySeverityAndAcknowledgedFalse(Alert.AlertSeverity severity);
}