package com.healthcare.HealthCare.service;


import com.healthcare.HealthCare.model.Alert;
import com.healthcare.HealthCare.repository.AlertRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AlertService {

    @Autowired
    private AlertRepository alertRepository;

    public Alert saveAlert(Alert alert) {
        return alertRepository.save(alert);
    }

    public List<Alert> getUnacknowledgedAlerts() {
        return alertRepository.findUnacknowledgedAlerts();
    }

    public List<Alert> getAlertsByPatientId(String patientId) {
        return alertRepository.findByPatientIdOrderByTimestampDesc(patientId);
    }

    public List<Alert> getCriticalAlerts() {
        return alertRepository.findBySeverityAndAcknowledgedFalse(Alert.AlertSeverity.CRITICAL);
    }

    public Alert acknowledgeAlert(Long alertId, String acknowledgedBy) {
        Alert alert = alertRepository.findById(alertId).orElse(null);
        if (alert != null) {
            alert.setAcknowledged(true);
            alert.setAcknowledgedBy(acknowledgedBy);
            alert.setAcknowledgedAt(LocalDateTime.now());
            return alertRepository.save(alert);
        }
        return null;
    }
}