package com.healthcare.HealthCare.service;

import com.healthcare.HealthCare.model.Alert;
import com.healthcare.HealthCare.model.VitalSigns;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AnomalyDetectorService {
    private static final Logger logger = LoggerFactory.getLogger(AnomalyDetectorService.class);

    @Autowired
    private AlertService alertService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private WebSocketService webSocketService;

    public void analyzeVitalSigns(VitalSigns vitalSigns) {
        checkHeartRate(vitalSigns);
        checkBloodPressure(vitalSigns);
        checkTemperature(vitalSigns);
        checkOxygenSaturation(vitalSigns);
        checkRespiratoryRate(vitalSigns);
    }

    private void checkHeartRate(VitalSigns vitalSigns) {
        int heartRate = vitalSigns.getHeartRate();
        Alert.AlertSeverity severity = null;
        String message = null;

        if (heartRate < 50) {
            severity = Alert.AlertSeverity.CRITICAL;
            message = "Critical bradycardia detected: Heart rate " + heartRate + " bpm";
        } else if (heartRate < 60) {
            severity = Alert.AlertSeverity.HIGH;
            message = "Bradycardia detected: Heart rate " + heartRate + " bpm";
        } else if (heartRate > 150) {
            severity = Alert.AlertSeverity.CRITICAL;
            message = "Critical tachycardia detected: Heart rate " + heartRate + " bpm";
        } else if (heartRate > 100) {
            severity = Alert.AlertSeverity.MEDIUM;
            message = "Tachycardia detected: Heart rate " + heartRate + " bpm";
        }

        if (severity != null) {
            createAndSendAlert(vitalSigns, Alert.AlertType.HEART_RATE, severity, message);
        }
    }

    private void checkBloodPressure(VitalSigns vitalSigns) {
        int systolic = vitalSigns.getSystolicBP();
        int diastolic = vitalSigns.getDiastolicBP();
        Alert.AlertSeverity severity = null;
        String message = null;

        if (systolic > 180 || diastolic > 120) {
            severity = Alert.AlertSeverity.CRITICAL;
            message = "Hypertensive crisis: BP " + systolic + "/" + diastolic + " mmHg";
        } else if (systolic > 140 || diastolic > 90) {
            severity = Alert.AlertSeverity.HIGH;
            message = "High blood pressure: BP " + systolic + "/" + diastolic + " mmHg";
        } else if (systolic < 90 || diastolic < 60) {
            severity = Alert.AlertSeverity.HIGH;
            message = "Low blood pressure: BP " + systolic + "/" + diastolic + " mmHg";
        }

        if (severity != null) {
            createAndSendAlert(vitalSigns, Alert.AlertType.BLOOD_PRESSURE, severity, message);
        }
    }

    private void checkTemperature(VitalSigns vitalSigns) {
        double temperature = vitalSigns.getTemperature();
        Alert.AlertSeverity severity = null;
        String message = null;

        if (temperature > 39.0) {
            severity = Alert.AlertSeverity.HIGH;
            message = "High fever detected: Temperature " + temperature + "°C";
        } else if (temperature > 38.0) {
            severity = Alert.AlertSeverity.MEDIUM;
            message = "Fever detected: Temperature " + temperature + "°C";
        } else if (temperature < 35.0) {
            severity = Alert.AlertSeverity.HIGH;
            message = "Hypothermia detected: Temperature " + temperature + "°C";
        }

        if (severity != null) {
            createAndSendAlert(vitalSigns, Alert.AlertType.TEMPERATURE, severity, message);
        }
    }

    private void checkOxygenSaturation(VitalSigns vitalSigns) {
        int oxygenSat = vitalSigns.getOxygenSaturation();
        Alert.AlertSeverity severity = null;
        String message = null;

        if (oxygenSat < 90) {
            severity = Alert.AlertSeverity.CRITICAL;
            message = "Critical hypoxemia: Oxygen saturation " + oxygenSat + "%";
        } else if (oxygenSat < 95) {
            severity = Alert.AlertSeverity.HIGH;
            message = "Low oxygen saturation: " + oxygenSat + "%";
        }

        if (severity != null) {
            createAndSendAlert(vitalSigns, Alert.AlertType.OXYGEN_SATURATION, severity, message);
        }
    }

    private void checkRespiratoryRate(VitalSigns vitalSigns) {
        int respRate = vitalSigns.getRespiratoryRate();
        Alert.AlertSeverity severity = null;
        String message = null;

        if (respRate < 8) {
            severity = Alert.AlertSeverity.CRITICAL;
            message = "Bradypnea detected: Respiratory rate " + respRate + " breaths/min";
        } else if (respRate > 30) {
            severity = Alert.AlertSeverity.HIGH;
            message = "Tachypnea detected: Respiratory rate " + respRate + " breaths/min";
        } else if (respRate > 25) {
            severity = Alert.AlertSeverity.MEDIUM;
            message = "Elevated respiratory rate: " + respRate + " breaths/min";
        }

        if (severity != null) {
            createAndSendAlert(vitalSigns, Alert.AlertType.RESPIRATORY_RATE, severity, message);
        }
    }

    private void createAndSendAlert(VitalSigns vitalSigns, Alert.AlertType type,
                                    Alert.AlertSeverity severity, String message) {
        Alert alert = new Alert(vitalSigns.getPatient(), type, severity, message);
        alertService.saveAlert(alert);

        logger.warn("Alert created for patient {}: {}",
                vitalSigns.getPatient().getPatientId(), message);

        // Send notifications
        if (severity == Alert.AlertSeverity.CRITICAL || severity == Alert.AlertSeverity.HIGH) {
            emailService.sendAlertEmail(alert);
        }

        webSocketService.sendAlertUpdate(alert);
    }
}